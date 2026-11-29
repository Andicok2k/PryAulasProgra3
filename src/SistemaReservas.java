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

    // Incluye reservas canceladas para conservar el historial.
    private ArrayList<Reserva> reservas;

    // Agenda vigente de cada aula, ordenada por hora de inicio.
    private HashMap<String, TreeMap<LocalDateTime, Reserva>> agendas;

    private int contador;

    public SistemaReservas(SistemaSalas salas, SistemaUsuarios usuarios) {
        this.salas = salas;
        this.usuarios = usuarios;
        reservas = new ArrayList<>();
        agendas = new HashMap<>();
        contador = 0;
    }

    // Vincula la lista de espera para asignar aulas al cancelar reservas.
    public void setEspera(SistemaEspera espera) {
        this.espera = espera;
    }

    // Obtiene la agenda del aula y la crea si aún no existe.
    private TreeMap<LocalDateTime, Reserva> agendaDe(String idSala) {

        if (!agendas.containsKey(idSala)) {
            agendas.put(idSala, new TreeMap<>());
        }

        return agendas.get(idSala);
    }

    private String siguienteId() {
        contador++;
        return "R-" + contador;
    }

    // Verifica que el horario solicitado cumpla las reglas de reserva.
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

    // Cuenta las reservas vigentes del usuario para una fecha.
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

    // Revisa las reservas cercanas para detectar cruces de horario.
    public boolean hayConflicto(String idSala, LocalDateTime inicio, LocalDateTime fin) {
        TreeMap<LocalDateTime, Reserva> agenda = agendaDe(idSala);

        Map.Entry<LocalDateTime, Reserva> anterior = agenda.floorEntry(inicio);

        if (anterior != null && anterior.getValue().getFin().isAfter(inicio)) {
            return true;
        }

        Map.Entry<LocalDateTime, Reserva> siguiente = agenda.ceilingEntry(inicio);

        if (siguiente != null && siguiente.getValue().getInicio().isBefore(fin)) {
            return true;
        }

        return false;

    }

    // Busca el aula disponible más ajustada al grupo.
    public Sala buscarSalaLibre(int personas, LocalDateTime inicio, LocalDateTime fin) {
        for (Sala sala : salas.candidatasPara(personas)) {
            if (!hayConflicto(sala.getId(), inicio, fin)) {
                return sala;
            }
        }

        return null;
    }

    // Crea una reserva en la primera aula disponible.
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

    // Crea una reserva en un aula concreta si cumple las reglas.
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

    // Devuelve las reservas del aula para la fecha indicada.
    public ArrayList<Reserva> agendaDelDia(String idSala, LocalDate fecha) {
        ArrayList<Reserva> resultado = new ArrayList<>();

        for (Reserva reserva : agendaDe(idSala).values()) {
            if (reserva.getInicio().toLocalDate().equals(fecha)) {
                resultado.add(reserva);
            }
        }

        return resultado;
    }

    // Cancela la reserva y ofrece el aula a la lista de espera.
    public void cancelarReserva(String idReserva, String bannerCancela) {
        Reserva reserva = null;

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

        if (espera != null) {
            espera.aulaLiberada(reserva.getSala());
        }
    }

    public ArrayList<Reserva> listarReservas() {
        return new ArrayList<>(reservas);
    }

    // Carga dos reservas de ejemplo para mañana.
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
