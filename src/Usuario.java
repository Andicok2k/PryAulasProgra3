public class Usuario {

    private String banner;      // no tiene setter: es inmodificable
    private String nombre;
    private String correo;
    private String rol;         // Estudiante, Profesor o Recepcionista
    private int faltas;         // solo para Estudiante y Profesor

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

    // Estudiantes y profesores reservan. El recepcionista solo gestiona
    public boolean puedeReservar() {
        return rol.equals("Estudiante") || rol.equals("Profesor");
    }

    // M4 llamara a este metodo en la entrega final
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
