import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class SistemaReservas {

    public static final int MAX_RESERVAS_POR_DIA = 2;
    public static final int MAX_HORAS = 2;
    public static final int MAX_PERSONAS = 8;
    public static final LocalTime APERTURA = LocalTime.of(8, 0);
    public static final LocalTime CIERRE = LocalTime.of(21, 0);

    private SistemaSalas salas;
    private SistemaUsuarios usuarios;
    private SistemaEspera espera;

    // Todas las reservas, incluso las canceladas
    private ArrayList<Reserva> reservas;

    // Clave: ID del aula. Valor: su agenda, con las reservas VIGENTES por hora de inicio
    private HashMap<String, TreeMap<LocalDateTime, Reserva>> agendas;

    private int contador;

    public SistemaReservas(SistemaSalas salas, SistemaUsuarios usuarios) {
        this.salas = salas;
        this.usuarios = usuarios;
        reservas = new ArrayList<>();
        agendas = new HashMap<>();
        contador = 0;
    }

    // Conecta M3 con M5 (ya hecho)
    public void setEspera(SistemaEspera espera) {
        this.espera = espera;
    }

    // Devuelve la agenda del aula y la crea vacia si no existe (ya hecho)
    private TreeMap<LocalDateTime, Reserva> agendaDe(String idSala) {

        if (!agendas.containsKey(idSala)) {
            agendas.put(idSala, new TreeMap<>());
        }

        return agendas.get(idSala);
    }

    // Genera R-1, R-2... (ya hecho)
    private String siguienteId() {
        contador++;
        return "R-" + contador;
    }

    // VALIDAR HORARIO. Cada error: throw new IllegalArgumentException("...")
    //   1. !fin.isAfter(inicio)                    -> "La hora de fin debe ser despues del inicio"
    //   2. inicio.toLocalDate() distinto al de fin (equals) -> "Debe ser el mismo dia"
    //   3. !inicio.isAfter(LocalDateTime.now())    -> "La fecha debe ser futura"
    //   4. inicio.toLocalTime().isBefore(APERTURA) o fin.toLocalTime().isAfter(CIERRE)
    //                                              -> "Fuera del horario de la biblioteca"
    //   5. Duration.between(inicio, fin).toMinutes() > MAX_HORAS * 60
    //                                              -> "La duracion maxima es de 2 horas"
    public void validarHorario(LocalDateTime inicio, LocalDateTime fin) {
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("La hora de fin debe ser despues del inicio");
        }

        if (!inicio.toLocalDate().equals(fin.toLocalDate())) {
            throw new IllegalArgumentException("Debe ser el mismo dia");
        }

        if (!inicio.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha debe ser futura");
        }

        if (inicio.toLocalTime().isBefore(APERTURA) || fin.toLocalTime().isAfter(CIERRE)) {
            throw new IllegalArgumentException("Fuera del horario de la biblioteca");
        }

        if (Duration.between(inicio, fin).toMinutes() > MAX_HORAS * 60) {
            throw new IllegalArgumentException("La duracion maxima es de 2 horas");
        }
    }

    //Busqueda lineal: cuenta las de ese usuario (mismo Banner),
    //en esa fecha y que NO esten "Cancelada"
    public int reservasDelDia(Usuario usuario, LocalDate fecha) {
        int cantidad = 0;

        for (Reserva reserva : reservas) {
            if (reserva.getUsuario().getBanner().equals(usuario.getBanner()) &&
                    reserva.getInicio().toLocalDate().equals(fecha) &&
                    !reserva.getEstado().equals("Cancelada")) {
                cantidad++;
            }
        }

        return cantidad;
    }

    // M3.2 DETECTAR CONFLICTO en la agenda de UN aula
    //   TreeMap<LocalDateTime, Reserva> agenda = agendaDe(idSala);
    //   Map.Entry<LocalDateTime, Reserva> anterior = agenda.floorEntry(inicio);
    //     -> hay conflicto si NO es null y su fin es despues (isAfter) de mi inicio
    //   Map.Entry<LocalDateTime, Reserva> siguiente = agenda.ceilingEntry(inicio);
    //     -> hay conflicto si NO es null y su inicio es antes (isBefore) de mi fin
    //   La reserva se saca con anterior.getValue()
    public boolean hayConflicto(String idSala, LocalDateTime inicio, LocalDateTime fin) {
        TreeMap<LocalDateTime, Reserva> agenda = agendaDe(idSala);

        // La reserva que empieza a mi misma hora o justo antes
        Map.Entry<LocalDateTime, Reserva> anterior = agenda.floorEntry(inicio);

        if (anterior != null && anterior.getValue().getFin().isAfter(inicio)) {
            return true;
        }

        // La reserva que empieza a mi misma hora o justo despues
        Map.Entry<LocalDateTime, Reserva> siguiente = agenda.ceilingEntry(inicio);

        if (siguiente != null && siguiente.getValue().getInicio().isBefore(fin)) {
            return true;
        }

        return false;

    }

    // BUSCAR AULA LIBRE. Recorre salas.candidatasPara(personas) y devuelve
    // la primera sin conflicto. Si ninguna sirve devuelve null
    public Sala buscarSalaLibre(int personas, LocalDateTime inicio, LocalDateTime fin) {
        for (Sala sala : salas.candidatasPara(personas)) {
            if (!hayConflicto(sala.getId(), inicio, fin)) {
                return sala;
            }
        }

        return null;
    }

    // M3.1 CREAR RESERVA con aula automatica
    //   1. personas < 1 o > MAX_PERSONAS -> "El numero de personas debe estar entre 1 y 8"
    //   2. validarHorario(inicio, fin)
    //   3. usuarios.buscarUsuario(banner), para avisar primero si no existe
    //   4. sala = buscarSalaLibre(...); si es null -> return null
    //      (la ventana lo usa para ofrecer la lista de espera)
    //   5. return crearReservaEnSala(...)
    public Reserva crearReserva(String banner, int personas,
                                LocalDateTime inicio, LocalDateTime fin) {
        if (personas < 1 || personas > MAX_PERSONAS) {
            throw new IllegalArgumentException("El numero de personas debe estar entre 1 y 8");
        }

        validarHorario(inicio, fin);
        usuarios.buscarUsuario(banner);

        Sala sala = buscarSalaLibre(personas, inicio, fin);

        if (sala == null) {
            return null;
        }

        return crearReservaEnSala(banner, sala.getId(), personas, inicio, fin);
    }

    // CREAR RESERVA EN UN AULA CONCRETA. Tambien la usa M5
    //   1. Buscar usuario; si !puedeReservar() -> "El recepcionista no puede reservar"
    //   2. validarHorario(inicio, fin)
    //   3. Buscar sala; si no esta activa      -> "El aula esta inactiva"
    //   4. personas < 1 o > capacidad          -> "El grupo no cabe en esa aula"
    //   5. reservasDelDia(...) >= MAX_RESERVAS_POR_DIA -> "Ya tiene el maximo de reservas del dia"
    //   6. hayConflicto(...)                   -> "Conflicto de horario en esa aula"
    //   7. Crear con siguienteId(), reservas.add(r), agendaDe(idSala).put(inicio, r), devolver
    public Reserva crearReservaEnSala(String banner, String idSala, int personas,
                                      LocalDateTime inicio, LocalDateTime fin) {

        Usuario usuario = usuarios.buscarUsuario(banner);

        if (!usuario.puedeReservar()) {
            throw new IllegalArgumentException("El recepcionista no puede reservar");
        }

        validarHorario(inicio, fin);

        Sala sala = salas.buscarSala(idSala);

        if (!sala.isActiva()) {
            throw new IllegalArgumentException("El aula esta inactiva");
        }

        if (personas < 1 || personas > sala.getCapacidad()) {
            throw new IllegalArgumentException("El grupo no cabe en esa aula");
        }

        if (reservasDelDia(usuario, inicio.toLocalDate()) >= MAX_RESERVAS_POR_DIA) {
            throw new IllegalArgumentException("Ya tiene el maximo de reservas del dia");
        }

        if (hayConflicto(idSala, inicio, fin)) {
            throw new IllegalArgumentException("Conflicto de horario en esa aula");
        }

        Reserva reserva = new Reserva(siguienteId(), usuario, sala, personas, inicio, fin);

        reservas.add(reserva);
        agendaDe(idSala).put(inicio, reserva);

        return reserva;
    }

    // M3.3 AGENDA DEL DIA. Recorre agendaDe(idSala).values() (ya sale ordenado por hora)
    // y guarda en un ArrayList las de esa fecha
    public ArrayList<Reserva> agendaDelDia(String idSala, LocalDate fecha) {
        ArrayList<Reserva> resultado = new ArrayList<>();

        for (Reserva reserva : agendaDe(idSala).values()) {
            if (reserva.getInicio().toLocalDate().equals(fecha)) {
                resultado.add(reserva);
            }
        }

        return resultado;
    }

    // M3.4 CANCELAR
    //   1. Busqueda lineal por ID; si no esta     -> "No existe una reserva con ese ID"
    //   2. Estado distinto de "Confirmada"        -> "La reserva ya no esta confirmada"
    //   3. Buscar a quien cancela. Debe tener el mismo Banner del dueno o rol "Recepcionista"
    //                                             -> "No tiene permiso para cancelar esta reserva"
    //   4. setEstado("Cancelada") y agendaDe(idSala).remove(reserva.getInicio())
    //   5. AL FINAL: if (espera != null) { espera.aulaLiberada(reserva.getSala()); }
    public void cancelarReserva(String idReserva, String bannerCancela) {
        Reserva reserva = null;

        // Busqueda lineal por ID
        for (Reserva r : reservas) {
            if (r.getId().equals(idReserva)) {
                reserva = r;
            }
        }

        if (reserva == null) {
            throw new IllegalArgumentException("No existe una reserva con ese ID");
        }

        if (!reserva.getEstado().equals("Confirmada")) {
            throw new IllegalArgumentException("La reserva ya no esta confirmada");
        }

        Usuario quienCancela = usuarios.buscarUsuario(bannerCancela);

        if (!quienCancela.getBanner().equals(reserva.getUsuario().getBanner()) &&
                !quienCancela.getRol().equals("Recepcionista")) {
            throw new IllegalArgumentException("No tiene permiso para cancelar esta reserva");
        }

        reserva.setEstado("Cancelada");
        agendaDe(reserva.getSala().getId()).remove(reserva.getInicio());

        // Avisar a M5 que el aula quedo libre
        if (espera != null) {
            espera.aulaLiberada(reserva.getSala());
        }
    }

    // Ya hecho: la ventana lo necesita
    public ArrayList<Reserva> listarReservas() {
        return new ArrayList<>(reservas);
    }

    // DATOS INICIALES (ya hecho). Dos reservas para manana.
    // Busca al usuario y al aula recorriendo las listas, para no depender de lo pendiente
    public void predefinir() {

        LocalDate manana = LocalDate.now().plusDays(1);

        for (Usuario u : usuarios.listarUsuarios()) {
            for (Sala s : salas.listarSalas()) {

                if (u.getBanner().equals("A001") && s.getId().equals("705")) {
                    guardarInicial(u, s, 8, manana.atTime(10, 0), manana.atTime(11, 0));
                }

                if (u.getBanner().equals("A003") && s.getId().equals("312")) {
                    guardarInicial(u, s, 4, manana.atTime(14, 0), manana.atTime(15, 30));
                }
            }
        }
    }

    private void guardarInicial(Usuario usuario, Sala sala, int personas,
                                LocalDateTime inicio, LocalDateTime fin) {

        Reserva reserva = new Reserva(siguienteId(), usuario, sala, personas, inicio, fin);

        reservas.add(reserva);
        agendaDe(sala.getId()).put(inicio, reserva);
    }
}
