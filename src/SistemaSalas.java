import java.util.ArrayList;

// M1 SALAS (version minima) - Responsable: Andres
public class SistemaSalas {

    public static final int PISO_MINIMO = -5;
    public static final int PISO_MAXIMO = 7;

    // Siempre ordenada por ID para poder usar busqueda binaria
    private ArrayList<Sala> salas;

    public SistemaSalas() {
        salas = new ArrayList<>();
    }

    // M1.1 ORDENAR POR ID CON BURBUJA
    // Como en el taller, pero el ID es String y se compara asi:
    //   salas.get(j).getId().compareTo(salas.get(j + 1).getId()) > 0
    // compareTo da positivo si el primero va DESPUES en orden alfabetico.
    public void ordenarPorIdBurbuja() {
        Sala aux;

        for (int i = 0; i < salas.size() - 1; i++) {
            for (int j = 0; j < salas.size() - 1 - i; j++) {

                if (salas.get(j).getId().compareTo(salas.get(j + 1).getId()) > 0) {
                    aux = salas.get(j);
                    salas.set(j, salas.get(j + 1));
                    salas.set(j + 1, aux);
                }
            }
        }
    }

    // M1.2 BUSQUEDA BINARIA POR ID. Devuelve la posicion o -1
    //   int comparacion = id.compareTo(salas.get(c).getId());
    //   comparacion == 0 -> lo encontro
    //   comparacion < 0  -> seguir por la izquierda
    //   comparacion > 0  -> seguir por la derecha
    public int buscarIndicePorId(String id) {
        int i = 0;
        int s = salas.size() - 1;
        int c;
        int comparacion;

        if (id == null || id.trim().isEmpty()) {
            return -1;
        }

        while (i <= s) {
            c = (i + s) / 2;
            comparacion = id.compareTo(salas.get(c).getId());

            if (comparacion == 0) {
                return c;
            }

            if (comparacion < 0) {
                s = c - 1;
            } else {
                i = c + 1;
            }
        }

        return -1;
    }

    // M1.3 CREAR AULA. Cada error: throw new IllegalArgumentException("...")
    //   1. ID vacio                          -> "El ID es obligatorio"
    //   2. capacidad distinta de 1,2,3,4,6,8 -> "La capacidad no es valida"
    //   3. piso fuera de PISO_MINIMO y PISO_MAXIMO -> "El piso no es valido"
    //   4. buscarIndicePorId(id) != -1       -> "Ya existe un aula con ese ID"
    //   5. Agregar a la lista, ordenar con burbuja y devolver la sala
    public Sala crearSala(String id, int capacidad, int piso) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID es obligatorio");
        }

        if (capacidad != 1 && capacidad != 2 && capacidad != 3 &&
                capacidad != 4 && capacidad != 6 && capacidad != 8) {
            throw new IllegalArgumentException("La capacidad no es valida");
        }

        if (piso < PISO_MINIMO || piso > PISO_MAXIMO) {
            throw new IllegalArgumentException("El piso no es valido");
        }

        if (buscarIndicePorId(id) != -1) {
            throw new IllegalArgumentException("Ya existe un aula con ese ID");
        }

        Sala sala = new Sala(id, capacidad, piso);

        salas.add(sala);
        ordenarPorIdBurbuja();

        return sala;
    }

    // M1.4 BUSCAR AULA. Si la posicion es -1 -> "No existe un aula con ese ID"
    public Sala buscarSala(String id) {
        int posicion = buscarIndicePorId(id);

        if (posicion == -1) {
            throw new IllegalArgumentException("No existe un aula con ese ID");
        }

        return salas.get(posicion);
    }

    // M1.5 AULAS DONDE CABE EL GRUPO, de la mas ajustada a la mas grande
    //   1. Busqueda lineal: activas y con capacidad >= personas, en un ArrayList nuevo
    //   2. Ordenar ESE ArrayList por capacidad ascendente con burbuja (j con j + 1)
    public ArrayList<Sala> candidatasPara(int personas) {
        ArrayList<Sala> resultado = new ArrayList<>();

        // Busqueda lineal: activas y donde cabe el grupo
        for (Sala sala : salas) {
            if (sala.isActiva() && sala.getCapacidad() >= personas) {
                resultado.add(sala);
            }
        }

        // Burbuja por capacidad: la mas ajustada queda primero
        Sala aux;

        for (int i = 0; i < resultado.size() - 1; i++) {
            for (int j = 0; j < resultado.size() - 1 - i; j++) {

                if (resultado.get(j).getCapacidad() > resultado.get(j + 1).getCapacidad()) {
                    aux = resultado.get(j);
                    resultado.set(j, resultado.get(j + 1));
                    resultado.set(j + 1, aux);
                }
            }
        }

        return resultado;
    }

    // M1.6 FILTRAR POR PISO. Busqueda lineal que devuelve un ArrayList nuevo
    public ArrayList<Sala> filtrarPorPiso(int piso) {
        ArrayList<Sala> resultado = new ArrayList<>();

        for (Sala sala : salas) {
            if (sala.getPiso() == piso) {
                resultado.add(sala);
            }
        }

        return resultado;
    }

    // M1.7 INACTIVAR. Motivo vacio -> "El motivo es obligatorio". Usa buscarSala
    public void inactivar(String id, String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("El motivo es obligatorio");
        }

        Sala sala = buscarSala(id);
        sala.inactivar(motivo);
    }

    // M1.8 ACTIVAR. Usa buscarSala
    public void activar(String id) {
        Sala sala = buscarSala(id);
        sala.activar();
    }

    // Ya hecho: la ventana lo necesita
    public ArrayList<Sala> listarSalas() {
        return new ArrayList<>(salas);
    }

    // DATOS INICIALES (ya hecho). Son FICTICIOS: cambien por aulas reales.
    // OJO: deben ir escritas en orden de ID para que sirva la busqueda binaria
    public void predefinir() {
        salas.add(new Sala("-102", 2, -1));
        salas.add(new Sala("-201", 1, -2));
        salas.add(new Sala("210", 3, 2));
        salas.add(new Sala("312", 4, 3));
        salas.add(new Sala("313", 4, 3));
        salas.add(new Sala("415", 6, 4));
        salas.add(new Sala("705", 8, 7));
    }
}
