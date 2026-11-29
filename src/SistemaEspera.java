import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.PriorityQueue;

public class SistemaEspera {

    private SistemaUsuarios usuarios;
    private SistemaReservas reservas;

    // Las solicitudes pendientes se ordenan por prioridad.
    private PriorityQueue<SolicitudEspera> cola;

    // Historial de solicitudes, sin importar su estado.
    private ArrayList<SolicitudEspera> solicitudes;

    private int contador;

    public SistemaEspera(SistemaUsuarios usuarios, SistemaReservas reservas) {
        this.usuarios = usuarios;
        this.reservas = reservas;
        solicitudes = new ArrayList<>();
        contador = 0;


        cola = new PriorityQueue<>(new Comparator<SolicitudEspera>() {
            @Override
            public int compare(SolicitudEspera a, SolicitudEspera b) {
                return compararPrioridad(a, b);
            }
        });
    }


    public int compararPrioridad(SolicitudEspera a, SolicitudEspera b) {
        // Menos faltas tiene mayor prioridad.
        if (a.getFaltas() != b.getFaltas()) {
            return a.getFaltas() - b.getFaltas();
        }

        // En empate, se respeta el orden de llegada.
        return a.getNumero() - b.getNumero();
    }


    public SolicitudEspera buscarActiva(String banner) {
        for (SolicitudEspera s : solicitudes) {
            if (s.getUsuario().getBanner().equals(banner) &&
                    s.getEstado().equals("En espera")) {
                return s;
            }
        }

        return null;
    }


    public void caducarVencidas() {
        for (SolicitudEspera s : solicitudes) {
            if (s.getEstado().equals("En espera") &&
                    !s.getInicio().isAfter(LocalDateTime.now())) {
                s.setEstado("Caducada");
            }
        }
    }

    // Agrega una solicitud si no hay un aula disponible para ese horario.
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

    // Asigna el aula liberada a la solicitud compatible con mayor prioridad.
    public void aulaLiberada(Sala sala) {
        caducarVencidas();

        ArrayList<SolicitudEspera> noAtendidas = new ArrayList<>();

        while (!cola.isEmpty()) {

            SolicitudEspera s = cola.poll();

            // Las solicitudes canceladas o vencidas se descartan.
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
                    // Si no cumple los límites de reserva, continúa en espera.
                }
            }

            if (!asignada) {
                noAtendidas.add(s);
            }
        }

        // Se agregan al final para evitar procesarlas de nuevo en este ciclo.
        cola.addAll(noAtendidas);
    }

    // Cancela la solicitud activa del usuario.
    public void cancelarSolicitud(String banner) {
        SolicitudEspera solicitud = buscarActiva(banner);

        if (solicitud == null) {
            throw new IllegalArgumentException("No tiene una solicitud activa");
        }

        // Se descarta de la cola cuando llegue su turno.
        solicitud.setEstado("Cancelada");
    }

    // Devuelve las solicitudes pendientes ordenadas por prioridad.
    public ArrayList<SolicitudEspera> colaOrdenada() {
        ArrayList<SolicitudEspera> lista = new ArrayList<>();

        for (SolicitudEspera s : cola) {
            if (s.getEstado().equals("En espera")) {
                lista.add(s);
            }
        }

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

    public ArrayList<SolicitudEspera> listarSolicitudes() {
        return new ArrayList<>(solicitudes);
    }
}
