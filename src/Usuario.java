public class Usuario {

    private String banner;      // Identificador único.
    private String nombre;
    private String correo;
    private String rol;         // Estudiante, Profesor o Recepcionista.
    private int faltas;         // Aplica a estudiantes y profesores.

    public Usuario(String banner, String nombre, String correo, String rol) {
        this.banner = banner;
        this.nombre = nombre;
        this.correo = correo;
        this.rol = rol;
        this.faltas = 0;
    }

    public String getBanner() {
        return banner;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getRol() {
        return rol;
    }

    public int getFaltas() {
        return faltas;
    }

    // Solo estudiantes y profesores pueden reservar.
    public boolean puedeReservar() {
        return rol.equals("Estudiante") || rol.equals("Profesor");
    }

    // Registra una falta para un usuario que puede reservar.
    public void registrarFalta() {

        if (!puedeReservar()) {
            throw new IllegalArgumentException(
                    "Solo estudiantes y profesores tienen faltas");
        }

        faltas++;
    }

    @Override
    public String toString() {
        String texto = banner +
                " | " + nombre +
                " | " + correo +
                " | " + rol;

        if (puedeReservar()) {
            texto = texto + " | Faltas: " + faltas;
        }

        return texto;
    }
}
