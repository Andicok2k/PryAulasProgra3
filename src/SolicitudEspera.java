import java.time.LocalDateTime;

public class SolicitudEspera {

    private int numero;             // Orden de llegada.
    private Usuario usuario;
    private int personas;
    private LocalDateTime inicio;   // Inicio solicitado.
    private LocalDateTime fin;
    private int faltas;             // Faltas al momento de anotarse.
    private String estado;          // En espera, Asignada, Cancelada o Caducada.
    private Reserva reserva;        // Reserva asignada, si existe.

    // La prioridad conserva las faltas al momento de anotarse.
    public SolicitudEspera(int numero, Usuario usuario, int personas,
                           LocalDateTime inicio, LocalDateTime fin) {

        this.numero = numero;
        this.usuario = usuario;
        this.personas = personas;
        this.inicio = inicio;
        this.fin = fin;
        this.faltas = usuario.getFaltas();
        this.estado = "En espera";
        this.reserva = null;
    }

    public int getNumero() {
        return numero;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public int getPersonas() {
        return personas;
    }

    public LocalDateTime getInicio() {
        return inicio;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public int getFaltas() {
        return faltas;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    @Override
    public String toString() {
        String texto = "E-" + numero +
                " | " + usuario.getBanner() +
                " | Faltas: " + faltas +
                " | Personas: " + personas +
                " | " + inicio.toLocalDate() +
                " | " + inicio.toLocalTime() + " a " + fin.toLocalTime() +
                " | " + estado;

        if (reserva != null) {
            texto = texto + " | " + reserva.getId() +
                    " en aula " + reserva.getSala().getId();
        }

        return texto;
    }
}
