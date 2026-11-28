import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;

public class SistemaEspera {

    private SistemaUsuarios usuarios;
    private SistemaReservas reservas;

    // El que tiene mas prioridad sale primero con poll()
    private PriorityQueue<SolicitudEspera> cola;

    // Todas las solicitudes, en cualquier estado
    private ArrayList<SolicitudEspera> solicitudes;

    private int contador;

    public SistemaEspera(SistemaUsuarios usuarios, SistemaReservas reservas) {
        this.usuarios = usuarios;
        this.reservas = reservas;
        solicitudes = new ArrayList<>();
        contador = 0;

        // El comparador le dice a la cola quien va primero
        cola = new PriorityQueue<>(new Comparator<SolicitudEspera>() {
            @Override
            public int compare(SolicitudEspera a, SolicitudEspera b) {
                return compararPrioridad(a, b);
            }
        });
    }

    // M5.1 COMPARAR PRIORIDAD. Negativo: a va primero. Positivo: b va primero
    //   1. Si tienen distintas faltas -> return a.getFaltas() - b.getFaltas();
    //   2. Si empatan, va primero quien se anoto antes -> return a.getNumero() - b.getNumero();
    public int compararPrioridad(SolicitudEspera a, SolicitudEspera b) {
        // Menos faltas va primero
        if (a.getFaltas() != b.getFaltas()) {
            return a.getFaltas() - b.getFaltas();
        }

        // Empate: va primero quien se anotó antes
        return a.getNumero() - b.getNumero();
    }

    // M5.2 BUSCAR SOLICITUD ACTIVA. Busqueda lineal en solicitudes:
    // mismo Banner y estado "En espera". Si no hay devuelve null
    public SolicitudEspera buscarActiva(String banner) {
        for (SolicitudEspera s : solicitudes) {
            if (s.getUsuario().getBanner().equals(banner) &&
                    s.getEstado().equals("En espera")) {
                return s;
            }
        }

        return null;
    }

    // M5.3 CADUCAR. Recorre solicitudes: las "En espera" cuyo inicio ya paso
    // (!getInicio().isAfter(LocalDateTime.now())) quedan "Caducada"
    public void caducarVencidas() {
        for (SolicitudEspera s : solicitudes) {
            if (s.getEstado().equals("En espera") &&
                    !s.getInicio().isAfter(LocalDateTime.now())) {
                s.setEstado("Caducada");
            }
        }
    }

    // M5.4 ANOTARSE. Cada error: throw new IllegalArgumentException("...")
    //   1. Buscar usuario; si !puedeReservar() -> "El recepcionista no puede anotarse"
    //   2. personas < 1 o > SistemaReservas.MAX_PERSONAS
    //                                    -> "El numero de personas debe estar entre 1 y 8"
    //   3. reservas.validarHorario(inicio, fin)
    //   4. caducarVencidas()
    //   5. buscarActiva(banner) != null  -> "Ya tiene una solicitud activa"
    //   6. reservas.buscarSalaLibre(...) != null -> "Hay aulas libres, reserve directamente"
    //   7. contador++, crear con ese numero, cola.add(s), solicitudes.add(s), devolver
    public SolicitudEspera anotarse(String banner, int personas,
                                    LocalDateTime inicio, LocalDateTime fin) {
        Usuario usuario = usuarios.buscarUsuario(banner);

        if (!usuario.puedeReservar()) {
            throw new IllegalArgumentException("El recepcionista no puede anotarse");
        }

        if (personas < 1 || personas > SistemaReservas.MAX_PERSONAS) {
            throw new IllegalArgumentException("El numero de personas debe estar entre 1 y 8");
        }

        reservas.validarHorario(inicio, fin);
        caducarVencidas();

        if (buscarActiva(banner) != null) {
            throw new IllegalArgumentException("Ya tiene una solicitud activa");
        }

        if (reservas.buscarSalaLibre(personas, inicio, fin) != null) {
            throw new IllegalArgumentException("Hay aulas libres, reserve directamente");
        }

        contador++;
        SolicitudEspera solicitud = new SolicitudEspera(contador, usuario, personas, inicio, fin);

        cola.add(solicitud);
        solicitudes.add(solicitud);

        return solicitud;
    }

    // M5.5 SE LIBERO UN AULA. M3 llama a este metodo al cancelar
    //   1. caducarVencidas()
    //   2. ArrayList<SolicitudEspera> noAtendidas = new ArrayList<>();
    //   3. while (!cola.isEmpty()):
    //        SolicitudEspera s = cola.poll();
    //        a. Si su estado NO es "En espera" -> continue  (eliminacion perezosa)
    //        b. boolean asignada = false;
    //        c. Si cabe en el aula y !reservas.hayConflicto(aula, s.getInicio(), s.getFin()):
    //             try   { Reserva r = reservas.crearReservaEnSala(...);
    //                     s.setEstado("Asignada"); s.setReserva(r); asignada = true; }
    //             catch (IllegalArgumentException ex) { no se pudo, ej. maximo del dia }
    //        d. Si !asignada -> noAtendidas.add(s)
    //   4. DESPUES del while: cola.addAll(noAtendidas)   (dentro seria infinito)
    public void aulaLiberada(Sala sala) {
        caducarVencidas();

        ArrayList<SolicitudEspera> noAtendidas = new ArrayList<>();

        while (!cola.isEmpty()) {

            // Sale la de mayor prioridad
            SolicitudEspera s = cola.poll();

            // Eliminacion perezosa: las canceladas o caducadas se descartan aqui
            if (!s.getEstado().equals("En espera")) {
                continue;
            }

            boolean asignada = false;

            if (s.getPersonas() <= sala.getCapacidad() &&
                    !reservas.hayConflicto(sala.getId(), s.getInicio(), s.getFin())) {
                try {
                    Reserva reserva = reservas.crearReservaEnSala(
                            s.getUsuario().getBanner(), sala.getId(),
                            s.getPersonas(), s.getInicio(), s.getFin());

                    s.setEstado("Asignada");
                    s.setReserva(reserva);
                    asignada = true;

                } catch (IllegalArgumentException ex) {
                    // No se pudo asignar, por ejemplo por el maximo de reservas del dia
                }
            }

            if (!asignada) {
                noAtendidas.add(s);
            }
        }

        // Se devuelven a la cola DESPUES del while; dentro seria un ciclo infinito
        cola.addAll(noAtendidas);
    }

    // M5.6 CANCELAR SOLICITUD (eliminacion perezosa)
    //   1. buscarActiva(banner); si es null -> "No tiene una solicitud activa"
    //   2. setEstado("Cancelada"). NO se saca de la cola: se ignora cuando salga con poll()
    public void cancelarSolicitud(String banner) {
        SolicitudEspera solicitud = buscarActiva(banner);

        if (solicitud == null) {
            throw new IllegalArgumentException("No tiene una solicitud activa");
        }

        // No se saca de la cola: se descarta cuando salga con poll()
        solicitud.setEstado("Cancelada");
    }

    // M5.7 COLA ORDENADA, sin vaciarla
    //   1. Copiar a un ArrayList solo las "En espera"
    //   2. Burbuja: intercambiar si compararPrioridad(lista.get(j), lista.get(j + 1)) > 0
    //   (recorrer una PriorityQueue con for NO da el orden correcto)
    public ArrayList<SolicitudEspera> colaOrdenada() {
        ArrayList<SolicitudEspera> lista = new ArrayList<>();

        for (SolicitudEspera s : cola) {
            if (s.getEstado().equals("En espera")) {
                lista.add(s);
            }
        }

        // Burbuja usando el mismo criterio de la cola
        SolicitudEspera aux;

        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = 0; j < lista.size() - 1 - i; j++) {

                if (compararPrioridad(lista.get(j), lista.get(j + 1)) > 0) {
                    aux = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, aux);
                }
            }
        }

        return lista;
    }

    // Ya hecho: la ventana lo necesita
    public ArrayList<SolicitudEspera> listarSolicitudes() {
        return new ArrayList<>(solicitudes);
    }
}
