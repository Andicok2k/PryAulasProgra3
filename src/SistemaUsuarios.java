import java.util.ArrayList;
import java.util.HashMap;

// M2 USUARIOS (version minima) - Responsable: Andres
public class SistemaUsuarios {

    // Clave: codigo Banner. Valor: el usuario
    private HashMap<String, Usuario> usuarios;

    public SistemaUsuarios() {
        usuarios = new HashMap<>();
    }

    // M2.1 REGISTRAR. Cada error: throw new IllegalArgumentException("...")
    //   1. Banner vacio                  -> "El Banner es obligatorio"
    //   2. Nombre vacio                  -> "El nombre es obligatorio"
    //   3. Rol distinto de Estudiante, Profesor, Recepcionista -> "El rol no es valido"
    //   4. usuarios.containsKey(banner)  -> "Ya existe un usuario con ese Banner"
    //   5. Crear, usuarios.put(banner, usuario) y devolverlo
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

    // M2.2 BUSCAR. usuarios.get(banner); si da null -> "Usuario no encontrado"
    public Usuario buscarUsuario(String banner) {
        Usuario usuario = usuarios.get(banner);

        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }

        return usuario;
    }

    // Ya hecho: un HashMap no tiene orden, por eso se copia y se ordena con burbuja.
    // Sirve de ejemplo de burbuja con compareTo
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

    // DATOS INICIALES (ya hecho). Personas FICTICIAS
    public void predefinir() {

        Usuario conFalta = new Usuario("A002", "Estudiante Dos", "dos@ejemplo.com", "Estudiante");

        // Con una falta, para mostrar que pierde prioridad en la lista de espera
        conFalta.registrarFalta();

        usuarios.put("A001", new Usuario("A001", "Estudiante Uno", "uno@ejemplo.com", "Estudiante"));
        usuarios.put("A002", conFalta);
        usuarios.put("A003", new Usuario("A003", "Estudiante Tres", "tres@ejemplo.com", "Estudiante"));
        usuarios.put("A004", new Usuario("A004", "Profesor Uno", "profe@ejemplo.com", "Profesor"));
        usuarios.put("A009", new Usuario("A009", "Recepcion", "recepcion@ejemplo.com", "Recepcionista"));
    }
}
