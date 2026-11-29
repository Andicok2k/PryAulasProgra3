import java.util.ArrayList;
import java.util.HashMap;

public class SistemaUsuarios {

    // Usuarios indexados por código Banner.
    private HashMap<String, Usuario> usuarios;

    public SistemaUsuarios() {
        usuarios = new HashMap<>();
    }

    // Registra un usuario con un Banner único.
    public Usuario registrar(String banner, String nombre, String correo, String rol) {
        if (banner == null || banner.trim().isEmpty()) {
            throw new IllegalArgumentException("El Banner es obligatorio");
        }

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (rol == null || (!rol.equals("Estudiante") &&
                !rol.equals("Profesor") && !rol.equals("Recepcionista"))) {
            throw new IllegalArgumentException("El rol no es valido");
        }

        if (usuarios.containsKey(banner)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese Banner");
        }

        Usuario usuario = new Usuario(banner, nombre, correo, rol);
        usuarios.put(banner, usuario);

        return usuario;
    }

    public Usuario buscarUsuario(String banner) {
        Usuario usuario = usuarios.get(banner);

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        return usuario;
    }

    // Devuelve los usuarios ordenados por Banner.
    public ArrayList<Usuario> listarUsuarios() {

        ArrayList<Usuario> lista = new ArrayList<>(usuarios.values());

        for (int i = 0; i < lista.size() - 1; i++) {
            for (int j = 0; j < lista.size() - 1 - i; j++) {

                if (lista.get(j).getBanner()
                        .compareTo(lista.get(j + 1).getBanner()) > 0) {

                    Usuario aux = lista.get(j);
                    lista.set(j, lista.get(j + 1));
                    lista.set(j + 1, aux);
                }
            }
        }

        return lista;
    }

    // Carga usuarios de ejemplo.
    public void predefinir() {

        Usuario conFalta = new Usuario("A002", "Estudiante Dos", "dos@ejemplo.com", "Estudiante");

        // Tiene una falta para mostrar cómo afecta la prioridad en la espera.
        conFalta.registrarFalta();

        usuarios.put("A001", new Usuario("A001", "Estudiante Uno", "uno@ejemplo.com", "Estudiante"));
        usuarios.put("A002", conFalta);
        usuarios.put("A003", new Usuario("A003", "Estudiante Tres", "tres@ejemplo.com", "Estudiante"));
        usuarios.put("A004", new Usuario("A004", "Profesor Uno", "profe@ejemplo.com", "Profesor"));
        usuarios.put("A009", new Usuario("A009", "Recepcion", "recepcion@ejemplo.com", "Recepcionista"));
    }
}
