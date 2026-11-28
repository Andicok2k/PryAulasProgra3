import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class Ventana {

    private JPanel Ventana;
    private JTabbedPane tabbedPane1;

    // RESERVAS (M3)
    private JTextField txtBanner;
    private JSpinner spnPersonas;
    private JTextField txtFecha;
    private JComboBox cmbInicio;
    private JComboBox cmbFin;
    private JComboBox cmbAula;
    private JButton btnReservar;
    private JButton btnVerAgenda;
    private JList<Reserva> lstReservas;
    private JTextField txtBannerCancela;
    private JButton btnCancelarReserva;

    // LISTA DE ESPERA (M5)
    private JTextField txtBannerEspera;
    private JSpinner spnPersonasEspera;
    private JTextField txtFechaEspera;
    private JComboBox cmbInicioEspera;
    private JComboBox cmbFinEspera;
    private JButton btnAnotarse;
    private JButton btnCancelarSolicitud;
    private JList<SolicitudEspera> lstCola;
    private JList<SolicitudEspera> lstSolicitudes;

    // AULAS (M1)
    private JTextField txtIdSala;
    private JComboBox cmbCapacidad;
    private JSpinner spnPiso;
    private JButton btnCrearSala;
    private JTextField txtBuscarSala;
    private JButton btnBuscarSala;
    private JSpinner spnFiltrarPiso;
    private JButton btnFiltrarPiso;
    private JButton btnMostrarTodas;
    private JList<Sala> lstSalas;
    private JTextField txtMotivo;
    private JButton btnInactivar;
    private JButton btnActivar;

    // USUARIOS (M2)
    private JTextField txtBannerNuevo;
    private JTextField txtNombre;
    private JTextField txtCorreo;
    private JComboBox cmbRol;
    private JButton btnRegistrar;
    private JList<Usuario> lstUsuarios;

    private SistemaSalas salas;
    private SistemaUsuarios usuarios;
    private SistemaReservas reservas;
    private SistemaEspera espera;

    public Ventana() {

        salas = new SistemaSalas();
        usuarios = new SistemaUsuarios();
        reservas = new SistemaReservas(salas, usuarios);
        espera = new SistemaEspera(usuarios, reservas);
        reservas.setEspera(espera);

        salas.predefinir();
        usuarios.predefinir();
        reservas.predefinir();

        prepararCampos();
        actualizarTodo();

        // RESERVAR
        btnReservar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String banner = leerTexto(txtBanner, "Banner");
                    int personas = (Integer) spnPersonas.getValue();
                    LocalDateTime inicio = leerFechaHora(txtFecha, cmbInicio);
                    LocalDateTime fin = leerFechaHora(txtFecha, cmbFin);
                    String aula = cmbAula.getSelectedItem().toString();

                    Reserva reserva;

                    if (aula.equals("Automatica")) {
                        reserva = reservas.crearReserva(
                                banner, personas, inicio, fin);
                    } else {
                        reserva = reservas.crearReservaEnSala(
                                banner, aula, personas, inicio, fin);
                    }

                    if (reserva != null) {
                        actualizarTodo();
                        JOptionPane.showMessageDialog(null,
                                "Reserva " + reserva.getId() +
                                        " confirmada en el aula " +
                                        reserva.getSala().getId());
                        return;
                    }

                    int respuesta = JOptionPane.showConfirmDialog(null,
                            "No hay aulas libres. Desea anotarse en la lista de espera?",
                            "Lista de espera", JOptionPane.YES_NO_OPTION);

                    if (respuesta == JOptionPane.YES_OPTION) {
                        SolicitudEspera s = espera.anotarse(
                                banner, personas, inicio, fin);
                        actualizarTodo();
                        JOptionPane.showMessageDialog(null,
                                "Solicitud E-" + s.getNumero() + " en espera");
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // VER AGENDA DEL AULA
        btnVerAgenda.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String aula = cmbAula.getSelectedItem().toString();

                    if (aula.equals("Automatica")) {
                        throw new Exception("Elija un aula para ver su agenda");
                    }

                    LocalDate fecha = leerFecha(txtFecha);
                    ArrayList<Reserva> agenda = reservas.agendaDelDia(aula, fecha);

                    String texto = "Aula " + aula + " - " + fecha + "\n";

                    if (agenda.isEmpty()) {
                        texto = texto + "Libre todo el dia";
                    }

                    for (Reserva r : agenda) {
                        texto = texto + r.getInicio().toLocalTime() + " a " +
                                r.getFin().toLocalTime() +
                                " ocupada (" + r.getId() + ")\n";
                    }

                    JOptionPane.showMessageDialog(null, texto);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // CANCELAR RESERVA
        btnCancelarReserva.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Reserva reserva = lstReservas.getSelectedValue();

                    if (reserva == null) {
                        throw new Exception("Seleccione una reserva de la lista");
                    }

                    String banner = leerTexto(txtBannerCancela, "Banner de quien cancela");

                    reservas.cancelarReserva(reserva.getId(), banner);

                    actualizarTodo();
                    JOptionPane.showMessageDialog(null,
                            "Reserva cancelada. Revise la lista de espera");

                } catch (Exception ex) {
                    actualizarTodo();
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // ANOTARSE EN LISTA DE ESPERA
        btnAnotarse.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String banner = leerTexto(txtBannerEspera, "Banner");
                    int personas = (Integer) spnPersonasEspera.getValue();
                    LocalDateTime inicio = leerFechaHora(txtFechaEspera, cmbInicioEspera);
                    LocalDateTime fin = leerFechaHora(txtFechaEspera, cmbFinEspera);

                    SolicitudEspera s = espera.anotarse(banner, personas, inicio, fin);

                    actualizarTodo();
                    JOptionPane.showMessageDialog(null,
                            "Solicitud E-" + s.getNumero() + " en espera");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // CANCELAR SOLICITUD
        btnCancelarSolicitud.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    espera.cancelarSolicitud(leerTexto(txtBannerEspera, "Banner"));

                    actualizarTodo();
                    JOptionPane.showMessageDialog(null, "Solicitud cancelada");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // CREAR AULA
        btnCrearSala.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String id = leerTexto(txtIdSala, "ID del aula");
                    int capacidad = Integer.parseInt(
                            cmbCapacidad.getSelectedItem().toString());
                    int piso = (Integer) spnPiso.getValue();

                    salas.crearSala(id, capacidad, piso);

                    txtIdSala.setText("");
                    actualizarTodo();
                    JOptionPane.showMessageDialog(null, "Aula creada correctamente");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // BUSCAR AULA POR ID
        btnBuscarSala.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Sala sala = salas.buscarSala(leerTexto(txtBuscarSala, "ID del aula"));

                    ArrayList<Sala> resultado = new ArrayList<>();
                    resultado.add(sala);
                    mostrarSalas(resultado);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // FILTRAR AULAS POR PISO
        btnFiltrarPiso.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    mostrarSalas(salas.filtrarPorPiso(
                            (Integer) spnFiltrarPiso.getValue()));

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // MOSTRAR TODAS LAS AULAS
        btnMostrarTodas.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarSalas(salas.listarSalas());
            }
        });

        // INACTIVAR AULA
        btnInactivar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Sala sala = lstSalas.getSelectedValue();

                    if (sala == null) {
                        throw new Exception("Seleccione un aula de la lista");
                    }

                    salas.inactivar(sala.getId(), leerTexto(txtMotivo, "Motivo"));

                    txtMotivo.setText("");
                    actualizarTodo();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // ACTIVAR AULA
        btnActivar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Sala sala = lstSalas.getSelectedValue();

                    if (sala == null) {
                        throw new Exception("Seleccione un aula de la lista");
                    }

                    salas.activar(sala.getId());
                    actualizarTodo();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });

        // REGISTRAR USUARIO
        btnRegistrar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String banner = leerTexto(txtBannerNuevo, "Banner");
                    String nombre = leerTexto(txtNombre, "Nombre");
                    String correo = txtCorreo.getText().trim();
                    String rol = cmbRol.getSelectedItem().toString();

                    usuarios.registrar(banner, nombre, correo, rol);

                    txtBannerNuevo.setText("");
                    txtNombre.setText("");
                    txtCorreo.setText("");
                    actualizarTodo();
                    JOptionPane.showMessageDialog(null, "Usuario registrado correctamente");

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });
    }

    // VALORES INICIALES DE LOS CAMPOS
    public void prepararCampos() {

        String manana = LocalDate.now().plusDays(1).toString();
        txtFecha.setText(manana);
        txtFechaEspera.setText(manana);

        spnPersonas.setModel(new SpinnerNumberModel(1, 1, SistemaReservas.MAX_PERSONAS, 1));
        spnPersonasEspera.setModel(new SpinnerNumberModel(1, 1, SistemaReservas.MAX_PERSONAS, 1));
        spnPiso.setModel(new SpinnerNumberModel(
                1, SistemaSalas.PISO_MINIMO, SistemaSalas.PISO_MAXIMO, 1));
        spnFiltrarPiso.setModel(new SpinnerNumberModel(
                1, SistemaSalas.PISO_MINIMO, SistemaSalas.PISO_MAXIMO, 1));

        // Horas cada 30 minutos, desde la apertura hasta el cierre
        LocalTime hora = SistemaReservas.APERTURA;

        while (!hora.isAfter(SistemaReservas.CIERRE)) {
            cmbInicio.addItem(hora.toString());
            cmbFin.addItem(hora.toString());
            cmbInicioEspera.addItem(hora.toString());
            cmbFinEspera.addItem(hora.toString());
            hora = hora.plusMinutes(30);
        }

        cmbFin.setSelectedIndex(2);
        cmbFinEspera.setSelectedIndex(2);

        String[] capacidades = {"1", "2", "3", "4", "6", "8"};

        for (String capacidad : capacidades) {
            cmbCapacidad.addItem(capacidad);
        }

        String[] roles = {"Estudiante", "Profesor", "Recepcionista"};

        for (String rol : roles) {
            cmbRol.addItem(rol);
        }
    }

    // ACTUALIZAR TODAS LAS LISTAS
    public void actualizarTodo() {

        DefaultListModel<Reserva> modeloReservas = new DefaultListModel<>();
        modeloReservas.addAll(reservas.listarReservas());
        lstReservas.setModel(modeloReservas);

        DefaultListModel<SolicitudEspera> modeloCola = new DefaultListModel<>();

        try {
            modeloCola.addAll(espera.colaOrdenada());
        } catch (UnsupportedOperationException ex) {
            // colaOrdenada todavia no esta programado
        }

        lstCola.setModel(modeloCola);

        DefaultListModel<SolicitudEspera> modeloSolicitudes = new DefaultListModel<>();
        modeloSolicitudes.addAll(espera.listarSolicitudes());
        lstSolicitudes.setModel(modeloSolicitudes);

        DefaultListModel<Usuario> modeloUsuarios = new DefaultListModel<>();
        modeloUsuarios.addAll(usuarios.listarUsuarios());
        lstUsuarios.setModel(modeloUsuarios);

        mostrarSalas(salas.listarSalas());

        Object seleccion = cmbAula.getSelectedItem();
        cmbAula.removeAllItems();
        cmbAula.addItem("Automatica");

        for (Sala sala : salas.listarSalas()) {
            cmbAula.addItem(sala.getId());
        }

        if (seleccion != null) {
            cmbAula.setSelectedItem(seleccion);
        }
    }

    public void mostrarSalas(ArrayList<Sala> lista) {
        DefaultListModel<Sala> modeloSalas = new DefaultListModel<>();
        modeloSalas.addAll(lista);
        lstSalas.setModel(modeloSalas);
    }

    // VALIDAR CAMPOS DE TEXTO
    public String leerTexto(JTextField campo, String nombre) throws Exception {

        String texto = campo.getText().trim();

        if (texto.isEmpty()) {
            throw new Exception("El campo " + nombre + " es obligatorio");
        }

        return texto;
    }

    // VALIDAR FECHA
    public LocalDate leerFecha(JTextField campo) throws Exception {

        String texto = leerTexto(campo, "Fecha");

        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException ex) {
            throw new Exception("La fecha debe ser AAAA-MM-DD, por ejemplo 2026-12-01");
        }
    }

    // UNIR FECHA Y HORA
    public LocalDateTime leerFechaHora(JTextField campo, JComboBox combo) throws Exception {

        LocalTime hora = LocalTime.parse(combo.getSelectedItem().toString());

        return leerFecha(campo).atTime(hora);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Aulas de estudio - Biblioteca UDLA");
        frame.setContentPane(new Ventana().Ventana);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setSize(900, 620);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
