import java.time.LocalDate;
import java.time.LocalDateTime;

// Corre los casos de verificacion sin ventana: OK, FALLA o PENDIENTE
public class PruebasConsola {

    static SistemaSalas salas;
    static SistemaUsuarios usuarios;
    static SistemaReservas reservas;
    static SistemaEspera espera;

    static int ok = 0;
    static int falla = 0;
    static int pendiente = 0;

    public static void main(String[] args) {

        String[] nombres = {
                "VF01 Reserva normal",
                "VF02 Conflicto de horario en la misma aula",
                "VF03 5 personas reciben aula de 6, no de 8",
                "VF04 Banner inexistente",
                "VF05 Anotarse cuando no hay aula",
                "VF06 Al cancelar, gana quien tiene menos faltas",
                "VF07 Empate de faltas: gana quien se anoto primero",
                "VF08 Anotarse dos veces",
                "VF09 Tercera reserva del dia",
                "VF10 Limite de horario: 19 a 21 si, 20 a 21:30 no, 7:30 no",
                "VF11 Mas de 2 horas",
                "VF12 Reservas seguidas no chocan",
                "VF13 El recepcionista no reserva ni tiene faltas",
                "VF14 No se cancela la reserva de otra persona",
                "VF15 Un aula inactiva se salta",
                "VF16 Si la primera pide otro horario, pasa a la siguiente",
                "VF17 Una solicitud cancelada no recibe aula",
                "VF18 Crear aula: queda en orden y la busqueda binaria la encuentra",
                "VF19 ID de aula repetido",
                "VF20 Banner repetido"
        };

        for (int i = 0; i < nombres.length; i++) {
            try {
                preparar();

                if (caso(i + 1)) {
                    ok++;
                    System.out.println("OK         " + nombres[i]);
                } else {
                    falla++;
                    System.out.println("FALLA      " + nombres[i]);
                }

            } catch (UnsupportedOperationException ex) {
                pendiente++;
                System.out.println("PENDIENTE  " + nombres[i] + "  <- " + ex.getMessage());

            } catch (Exception ex) {
                falla++;
                System.out.println("FALLA      " + nombres[i] + "  <- " + ex);
            }
        }

        System.out.println();
        System.out.println("OK: " + ok + "   FALLA: " + falla + "   PENDIENTE: " + pendiente);
    }

    // Cada caso empieza con datos nuevos
    static void preparar() {
        salas = new SistemaSalas();
        usuarios = new SistemaUsuarios();
        reservas = new SistemaReservas(salas, usuarios);
        espera = new SistemaEspera(usuarios, reservas);
        reservas.setEspera(espera);

        salas.predefinir();
        usuarios.predefinir();
    }

    // Manana a esa hora
    static LocalDateTime h(int hora, int minuto) {
        return LocalDate.now().plusDays(1).atTime(hora, minuto);
    }

    // true si reservar da un error cuyo mensaje contiene el texto
    static boolean errorAlReservar(String banner, int personas,
                                   LocalDateTime inicio, LocalDateTime fin, String texto) {
        try {
            reservas.crearReserva(banner, personas, inicio, fin);
            return false;
        } catch (IllegalArgumentException ex) {
            return ex.getMessage().toLowerCase().contains(texto);
        }
    }

    static boolean caso(int numero) {

        Reserva r;
        SolicitudEspera s1;
        SolicitudEspera s2;

        switch (numero) {
            case 1:
                r = reservas.crearReserva("A001", 4, h(14, 0), h(15, 30));
                return r.getSala().getId().equals("312") && r.getEstado().equals("Confirmada");

            case 2:
                reservas.crearReservaEnSala("A001", "312", 4, h(14, 0), h(15, 30));
                try {
                    reservas.crearReservaEnSala("A003", "312", 4, h(15, 0), h(16, 0));
                    return false;
                } catch (IllegalArgumentException ex) {
                    return ex.getMessage().toLowerCase().contains("conflicto");
                }

            case 3:
                r = reservas.crearReserva("A001", 5, h(10, 0), h(11, 0));
                return r.getSala().getCapacidad() == 6;

            case 4:
                return errorAlReservar("NOEXISTE", 2, h(10, 0), h(11, 0), "no encontrado");

            case 5:
                reservas.crearReserva("A001", 8, h(10, 0), h(11, 0));
                if (reservas.crearReserva("A003", 8, h(10, 0), h(11, 0)) != null) {
                    return false;
                }
                s1 = espera.anotarse("A003", 8, h(10, 0), h(11, 0));
                return s1.getEstado().equals("En espera") && espera.colaOrdenada().size() == 1;

            case 6:
                r = reservas.crearReserva("A001", 8, h(10, 0), h(11, 0));
                s1 = espera.anotarse("A002", 8, h(10, 0), h(11, 0));
                s2 = espera.anotarse("A004", 8, h(10, 0), h(11, 0));
                if (espera.colaOrdenada().get(0) != s2) {
                    return false;
                }
                reservas.cancelarReserva(r.getId(), "A001");
                return s2.getEstado().equals("Asignada")
                        && s2.getReserva().getSala().getId().equals("705")
                        && s1.getEstado().equals("En espera")
                        && espera.colaOrdenada().size() == 1;

            case 7:
                r = reservas.crearReserva("A001", 8, h(10, 0), h(11, 0));
                s1 = espera.anotarse("A003", 8, h(10, 0), h(11, 0));
                s2 = espera.anotarse("A004", 8, h(10, 0), h(11, 0));
                reservas.cancelarReserva(r.getId(), "A009");
                return s1.getEstado().equals("Asignada") && s2.getEstado().equals("En espera");

            case 8:
                reservas.crearReserva("A001", 8, h(10, 0), h(11, 0));
                espera.anotarse("A003", 8, h(10, 0), h(11, 0));
                try {
                    espera.anotarse("A003", 8, h(10, 0), h(11, 0));
                    return false;
                } catch (IllegalArgumentException ex) {
                    return ex.getMessage().toLowerCase().contains("solicitud activa");
                }

            case 9:
                reservas.crearReserva("A001", 2, h(8, 0), h(9, 0));
                reservas.crearReserva("A001", 2, h(10, 0), h(11, 0));
                return errorAlReservar("A001", 2, h(12, 0), h(13, 0), "maximo de reservas");

            case 10:
                reservas.crearReserva("A001", 2, h(19, 0), h(21, 0));
                return errorAlReservar("A003", 2, h(20, 0), h(21, 30), "horario de la biblioteca")
                        && errorAlReservar("A003", 2, h(7, 30), h(8, 30), "horario de la biblioteca");

            case 11:
                return errorAlReservar("A001", 2, h(10, 0), h(12, 30), "duracion");

            case 12:
                reservas.crearReservaEnSala("A001", "312", 4, h(10, 0), h(11, 0));
                reservas.crearReservaEnSala("A003", "312", 4, h(11, 0), h(12, 0));
                reservas.crearReservaEnSala("A004", "312", 4, h(9, 0), h(10, 0));
                return reservas.agendaDelDia("312", h(9, 0).toLocalDate()).size() == 3;

            case 13:
                if (!errorAlReservar("A009", 2, h(10, 0), h(11, 0), "recepcionista")) {
                    return false;
                }
                try {
                    usuarios.buscarUsuario("A009").registrarFalta();
                    return false;
                } catch (IllegalArgumentException ex) {
                    return true;
                }

            case 14:
                r = reservas.crearReserva("A001", 2, h(10, 0), h(11, 0));
                try {
                    reservas.cancelarReserva(r.getId(), "A003");
                    return false;
                } catch (IllegalArgumentException ex) {
                    return ex.getMessage().toLowerCase().contains("permiso")
                            && r.getEstado().equals("Confirmada");
                }

            case 15:
                salas.inactivar("415", "Reparacion");
                r = reservas.crearReserva("A001", 5, h(10, 0), h(11, 0));
                return r.getSala().getId().equals("705");

            case 16:
                reservas.crearReserva("A001", 8, h(15, 0), h(16, 0));
                r = reservas.crearReserva("A001", 8, h(10, 0), h(11, 0));
                s1 = espera.anotarse("A003", 8, h(15, 0), h(16, 0));
                s2 = espera.anotarse("A004", 8, h(10, 0), h(11, 0));
                reservas.cancelarReserva(r.getId(), "A001");
                return s1.getEstado().equals("En espera") && s2.getEstado().equals("Asignada");

            case 17:
                r = reservas.crearReserva("A001", 8, h(10, 0), h(11, 0));
                s1 = espera.anotarse("A003", 8, h(10, 0), h(11, 0));
                s2 = espera.anotarse("A004", 8, h(10, 0), h(11, 0));
                espera.cancelarSolicitud("A003");
                reservas.cancelarReserva(r.getId(), "A001");
                return s1.getEstado().equals("Cancelada") && s2.getEstado().equals("Asignada");

            case 18:
                salas.crearSala("250", 3, 2);
                return salas.listarSalas().get(3).getId().equals("250")
                        && salas.buscarSala("250").getCapacidad() == 3
                        && salas.buscarSala("705").getCapacidad() == 8
                        && salas.buscarIndicePorId("999") == -1;

            case 19:
                try {
                    salas.crearSala("312", 4, 3);
                    return false;
                } catch (IllegalArgumentException ex) {
                    return ex.getMessage().toLowerCase().contains("ya existe");
                }

            case 20:
                usuarios.registrar("A050", "Nuevo", "", "Profesor");
                try {
                    usuarios.registrar("A001", "Otro", "", "Estudiante");
                    return false;
                } catch (IllegalArgumentException ex) {
                    return ex.getMessage().toLowerCase().contains("ya existe")
                            && usuarios.buscarUsuario("A050").getRol().equals("Profesor");
                }

            default:
                return false;
        }
    }
}
