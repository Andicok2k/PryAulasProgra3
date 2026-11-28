public class Sala {

    private String id;          // igual al numero del aula: "312", "-201"
    private int capacidad;
    private int piso;
    private boolean activa;
    private String motivo;

    public Sala(String id, int capacidad, int piso) {
        this.id = id;
        this.capacidad = capacidad;
        this.piso = piso;
        this.activa = true;
        this.motivo = "";
    }

    public String getId() {
        return id;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public int getPiso() {
        return piso;
    }

    public boolean isActiva() {
        return activa;
    }

    public String getMotivo() {
        return motivo;
    }

    public void inactivar(String motivo) {
        this.activa = false;
        this.motivo = motivo;
    }

    public void activar() {
        this.activa = true;
        this.motivo = "";
    }

    @Override
    public String toString() {
        String estado = "Activa";

        if (!activa) {
            estado = "Inactiva (" + motivo + ")";
        }

        return "Aula " + id +
                " | Piso: " + piso +
                " | Capacidad: " + capacidad +
                " | " + estado;
    }
}
