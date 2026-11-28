import java.time.LocalDateTime;

public class Reserva {

    private String id;
    private Usuario usuario;
    private Sala sala;
    private int personas;
    private LocalDateTime inicio;
    private LocalDateTime fin;
    private String estado;      // Confirmada o Cancelada (M4 agregara mas)

    public Reserva(String id, Usuario usuario, Sala sala, int personas,
                   LocalDateTime inicio, LocalDateTime fin) {

        this.id = id;
        this.usuario = usuario;
        this.sala = sala;
        this.personas = personas;
        this.inicio = inicio;
        this.fin = fin;
        this.estado = "Confirmada";
    }

    public String getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Sala getSala() {
        return sala;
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

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public String toString() {
        return id +
                " | " + usuario.getBanner() +
                " | Aula " + sala.getId() +
                " | Personas: " + personas +
                " | " + inicio.toLocalDate() +
                " | " + inicio.toLocalTime() + " a " + fin.toLocalTime() +
                " | " + estado;
    }
}
