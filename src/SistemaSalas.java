import java.util.ArrayList;

public class SistemaSalas {

    public static final int PISO_MINIMO = -5;
    public static final int PISO_MAXIMO = 7;

    // Las salas se mantienen ordenadas por ID.
    private ArrayList<Sala> salas;

    public SistemaSalas() {
        salas = new ArrayList<>();
    }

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

    // Busca el índice de una sala por ID; devuelve -1 si no existe.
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

    // Crea una sala y mantiene la lista ordenada por ID.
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

    public Sala buscarSala(String id) {
        int posicion = buscarIndicePorId(id);

        if (posicion == -1) {
            throw new IllegalArgumentException("No existe un aula con ese ID");
        }

        return salas.get(posicion);
    }

    // Devuelve las salas activas ordenadas de menor a mayor capacidad suficiente.
    public ArrayList<Sala> candidatasPara(int personas) {
        ArrayList<Sala> resultado = new ArrayList<>();

        for (Sala sala : salas) {
            if (sala.isActiva() && sala.getCapacidad() >= personas) {
                resultado.add(sala);
            }
        }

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

    public ArrayList<Sala> filtrarPorPiso(int piso) {
        ArrayList<Sala> resultado = new ArrayList<>();

        for (Sala sala : salas) {
            if (sala.getPiso() == piso) {
                resultado.add(sala);
            }
        }

        return resultado;
    }

    public void inactivar(String id, String motivo) {
        if (motivo == null || motivo.trim().isEmpty()) {
            throw new IllegalArgumentException("El motivo es obligatorio");
        }

        Sala sala = buscarSala(id);
        sala.inactivar(motivo);
    }

    public void activar(String id) {
        Sala sala = buscarSala(id);
        sala.activar();
    }

    public ArrayList<Sala> listarSalas() {
        return new ArrayList<>(salas);
    }

    // Carga las salas de ejemplo en orden de ID.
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
