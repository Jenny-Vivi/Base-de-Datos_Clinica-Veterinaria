package controlador;

import DAO.*;
import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.ListModel;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import modelo.ValidacionVeterinario;
import modelo.Veterinario;
import vista.VentanaPrincipal;

/**
 *
 * @author USER
 */
public class VeterinarioControlador {

    private VentanaPrincipal vista;
    private VeterinarioDAO veterinarioDAO;
    private EspecialidadDAO especialidadDAO;

    public VeterinarioControlador(VentanaPrincipal vista) {
        this.vista = vista;
        this.veterinarioDAO = new VeterinarioDAO();
        this.especialidadDAO = new EspecialidadDAO();

        cargarEspecialidad();

        Timer timer = new Timer(5000, e -> {
            cargarEspecialidad();
        });
        timer.start();
//Recarga especialidades cada vez que se muestra el panel

        vista.getPanelAgregar().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent evt) {
                cargarEspecialidad();
            }
        });

        vista.getPanelmodificarybuscar().addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent evt) {
                cargarEspecialidadModificar();
            }
        });

        //  botones
        vista.getPanelAgregar().getBtnAgregarVeterinario().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                agregarVeterinario();
            }

        });

        vista.getPanellistar().getBtnListar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                listarVeterinario();
            }

        });

        vista.getPanelmodificarybuscar().getBtnBuscar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                buscarVeterinario();
            }

        });

        vista.getPanelmodificarybuscar().getBtnmodificar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                modificarVeterinario();
            }

        });

        vista.getPaneleliminar().getBtneliminar().addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                eliminarVeterinario();
            }

        });
    }

    public void agregarVeterinario() {
        String codigo = vista.getPanelAgregar().getTxtcodigo().getText();
        String nombre = vista.getPanelAgregar().getTxtNombre().getText();
        String apellido = vista.getPanelAgregar().getTxtApellido().getText();
        Date fechaNac = vista.getPanelAgregar().getCalFechaNacimiento().getDate();

        // Validación para campos vacíos
        if (codigo.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || fechaNac == null) {
            JOptionPane.showMessageDialog(null, "Por favor, llene todos los campos antes de agregar.", "Campos vacíos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Validar seleccion de especialidades
        int[] especialidadesSeleccionadas = vista.getPanelAgregar().getjLEspecialidad().getSelectedIndices();
        if (especialidadesSeleccionadas.length == 0) {
            JOptionPane.showMessageDialog(null, "Debe seleccionar al menos una especialidad.");
            return;
        }

        // Validaciones
        if (!ValidacionVeterinario.validarNumero(codigo)) {
            JOptionPane.showMessageDialog(null, "El código debe ser un número entero positivo.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Debe ingresar el nombre del veterinario.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        } else if (!ValidacionVeterinario.validarNombre(nombre)) {
            JOptionPane.showMessageDialog(null, "El nombre debe empezar con mayúscula y solo contener letras.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (apellido.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Debe ingresar el apellido del veterinario.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        } else if (!ValidacionVeterinario.validarNombre(apellido)) {
            JOptionPane.showMessageDialog(null, "El apellido debe empezar con mayúscula y solo contener letras.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (fechaNac == null) {
            JOptionPane.showMessageDialog(null, "Debe seleccionar la fecha de nacimiento.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        } else {
        }

        int cod = Integer.parseInt(codigo);

        // Validar si ya existe
        if (veterinarioDAO.existeVeterinario(cod)) {
            Veterinario existente = veterinarioDAO.obtenerVeterinarioPorCodigo(cod);

            if (existente != null) {
                JOptionPane.showMessageDialog(null,
                        "El código " + cod + " ya fue asignado al veterinario: "
                        + existente.getNombre() + " " + existente.getApellido());
            } else {
                JOptionPane.showMessageDialog(null,
                        "El código " + cod + " ya fue asignado a un veterinario.");
            }

            vista.getPanelAgregar().getTxtcodigo().setText(""); // Borra solo el campo codigo
            return;
        }

        // Fecha
        // Date fechaNac = vista.getPanelAgregar().getCalFechaNacimiento().getDate();
        SimpleDateFormat formato = new SimpleDateFormat("dd-MM-yyyy");
        String fechaNacimiento = formato.format(fechaNac);

        // Crear objeto Veterinario sin especialidad todavía
        Veterinario j = new Veterinario(cod, nombre, apellido, fechaNacimiento);
        boolean resultado = veterinarioDAO.agregarVeterinario(j);

        if (resultado) {
            // Asociar especialidades
            for (int index : especialidadesSeleccionadas) {
                String especialidad = vista.getPanelAgregar().getjLEspecialidad().getModel().getElementAt(index);
                int idEspecialidad = especialidadDAO.obtenerIdPorDescripcion(especialidad);
                veterinarioDAO.agregarVeterinarioEspecialidad(cod, idEspecialidad);
            }

            JOptionPane.showMessageDialog(null, "El veterinario fue agregado");
            limpiar();
        } else {
            JOptionPane.showMessageDialog(null, "No se agrego el veterinario");
        }
    }

    public void limpiar() {
        vista.getPanelAgregar().getTxtcodigo().setText("");
        vista.getPanelAgregar().getTxtNombre().setText("");
        vista.getPanelAgregar().getTxtApellido().setText("");
        vista.getPanelAgregar().getCalFechaNacimiento().setDate(null);
        vista.getPanelAgregar().getjLEspecialidad().setSelectedIndex(0);
    }

    public void cargarEspecialidad() {
        DefaultListModel<String> modelo = new DefaultListModel<>();
        ResultSet listado = especialidadDAO.listarEspecialidad();
        try {
            while (listado.next()) {
                String descripcion = listado.getString("nombreEspecialidad");
                modelo.addElement(descripcion);
            }
            vista.getPanelAgregar().getjLEspecialidad().setModel(modelo);
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioControlador.class.getName()).log(Level.SEVERE, null, ex);
        }
        vista.getPanelAgregar().getjLEspecialidad().setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

    }

    public void cargarEspecialidadModificar() {
        DefaultListModel<String> modelo = new DefaultListModel<>();
        ResultSet listado = especialidadDAO.listarEspecialidad();
        try {
            while (listado.next()) {
                String descripcion = listado.getString("nombreEspecialidad");
                modelo.addElement(descripcion);
            }
            vista.getPanelmodificarybuscar().getjLEspecialidad().setModel(modelo);
        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioControlador.class.getName()).log(Level.SEVERE, null, ex);
        }

        vista.getPanelmodificarybuscar().getjLEspecialidad().setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
    }

    public void listarVeterinario() {
        DefaultTableModel modeloTabla = (DefaultTableModel) vista.getPanellistar().getTablalistar().getModel();
        modeloTabla.setRowCount(0); // Limpiar tabla

        ResultSet listado = veterinarioDAO.listarVeterinariosSimples();
        try {
            while (listado.next()) {
                int codigo = listado.getInt("codVeterinario");
                String nombre = listado.getString("nombresVeterinario");
                String apellido = listado.getString("apellidosVeterinario");
                String fechaNacimiento = listado.getString("fechaNacimientoVeterinario");

                ArrayList<String> especialidades = veterinarioDAO.obtenerEspecialidadesPorVeterinario(codigo);
                String especialidadesTexto = String.join(", ", especialidades);

                modeloTabla.addRow(new Object[]{codigo, nombre, apellido, fechaNacimiento, especialidadesTexto});

                vista.getPanellistar().getTablalistar().setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

            }
            // Ajuste automático por contenido de cada columna
            JTable tabla = vista.getPanellistar().getTablalistar();
            for (int columna = 0; columna < tabla.getColumnCount(); columna++) {
                TableColumn tableColumn = tabla.getColumnModel().getColumn(columna);
                int anchoMaximo = 0;

                for (int fila = 0; fila < tabla.getRowCount(); fila++) {
                    TableCellRenderer renderer = tabla.getCellRenderer(fila, columna);
                    Component componente = tabla.prepareRenderer(renderer, fila, columna);
                    anchoMaximo = Math.max(componente.getPreferredSize().width, anchoMaximo);
                }

                tableColumn.setPreferredWidth(anchoMaximo + 20); // margen extra
            }

        } catch (SQLException ex) {
            Logger.getLogger(VeterinarioControlador.class.getName()).log(Level.SEVERE, null, ex);
        }

    }

    public void buscarVeterinario() {
        String codigo = vista.getPanelmodificarybuscar().getTxtcodbuscar().getText();

        if (!ValidacionVeterinario.validarNumero(codigo)) {
            JOptionPane.showMessageDialog(null, "Codigo invalido");
            return;
        }

        ArrayList<String> datos = veterinarioDAO.buscarVeterinario(Integer.parseInt(codigo));

        if (datos.size() == 0) {
            JOptionPane.showMessageDialog(null, "No existe el código que ha digitado");
            //limpiar();
        } else {
            vista.getPanelmodificarybuscar().getTxtNombreBuscar().setText(datos.get(0));
            vista.getPanelmodificarybuscar().getTxtApellidobuscar().setText(datos.get(1));
            try {
                Date fecha = new SimpleDateFormat("dd-MM-yyyy").parse(datos.get(2));
                vista.getPanelmodificarybuscar().getCalFechaNacimiento().setDate(fecha);
            } catch (ParseException ex) {
                Logger.getLogger(VeterinarioControlador.class.getName()).log(Level.SEVERE, null, ex);
            }

            // Seleccionar las especialidades correspondientes
            JList<String> lista = vista.getPanelmodificarybuscar().getjLEspecialidad();
            ListModel<String> modelo = lista.getModel();

            int[] indicesSeleccionados = datos.subList(3, datos.size()).stream()
                    .mapToInt(especialidad -> {
                        for (int i = 0; i < modelo.getSize(); i++) {
                            if (modelo.getElementAt(i).equals(especialidad)) {
                                return i;
                            }
                        }
                        return -1;
                    }).filter(i -> i != -1).toArray();

            lista.setSelectedIndices(indicesSeleccionados);
            vista.getPanelmodificarybuscar().getTxtcodbuscar().setEnabled(false); // Bloquear código
        }
    }

    public void modificarVeterinario() {
        String codigo = vista.getPanelmodificarybuscar().getTxtcodbuscar().getText().trim();
        String nombre = vista.getPanelmodificarybuscar().getTxtNombreBuscar().getText().trim();
        String apellido = vista.getPanelmodificarybuscar().getTxtApellidobuscar().getText().trim();
        Date fechaNac = vista.getPanelmodificarybuscar().getCalFechaNacimiento().getDate();

        // ✅ Validación previa para evitar errores
        if (codigo.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || fechaNac == null) {
            JOptionPane.showMessageDialog(null, "Todos los campos deben estar completos, incluyendo la fecha", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd-MM-yyyy");
        String fechaNacimiento = formato.format(fechaNac);

        if (!ValidacionVeterinario.validarNumero(codigo) || !ValidacionVeterinario.validarNombre(nombre)) {
            JOptionPane.showMessageDialog(null, "Los datos no corresponden", "Error", JOptionPane.ERROR_MESSAGE);
        } else {
            int cod = Integer.parseInt(codigo);

            if (!veterinarioDAO.existeVeterinario(cod)) {
                JOptionPane.showMessageDialog(null, "No existe el código que ha digitado", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Veterinario v = new Veterinario(cod, nombre, apellido, fechaNacimiento);
            boolean resultado = veterinarioDAO.actualizarVeterinario(v);

            if (resultado) {
                // Eliminar las especialidades anteriores
                veterinarioDAO.eliminarVeterinarioEspecialidades(cod);

                // Agregar las nuevas especialidades
                int[] seleccionados = vista.getPanelmodificarybuscar().getjLEspecialidad().getSelectedIndices();
                ListModel<String> modelo = vista.getPanelmodificarybuscar().getjLEspecialidad().getModel();

                for (int i : seleccionados) {
                    String nombreEsp = modelo.getElementAt(i);
                    int idEsp = especialidadDAO.obtenerIdPorDescripcion(nombreEsp);
                    veterinarioDAO.agregarVeterinarioEspecialidad(cod, idEsp);
                }

                JOptionPane.showMessageDialog(null, "El veterinario fue modificado");
                limpiarModificar();
                listarVeterinario();
            } else {
                JOptionPane.showMessageDialog(null, "“No existe el código que ha digitado", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void limpiarModificar() {
        vista.getPanelmodificarybuscar().getTxtcodbuscar().setText("");
        vista.getPanelmodificarybuscar().getTxtNombreBuscar().setText("");
        vista.getPanelmodificarybuscar().getTxtApellidobuscar().setText("");
        vista.getPanelmodificarybuscar().getCalFechaNacimiento().setDate(null);
        vista.getPanelmodificarybuscar().getjLEspecialidad().clearSelection();
        vista.getPanelmodificarybuscar().getTxtcodbuscar().setEnabled(true); // Desbloquear para nueva búsqueda
    }

    public void eliminarVeterinario() {
        try {
            int codVeterinario = Integer.parseInt(vista.getPaneleliminar().getTxtCodigo());

            // Verificar si existe el código
            if (!veterinarioDAO.existeCodigo(codVeterinario)) {
                JOptionPane.showMessageDialog(null, "No existe el código que ha digitado", "Error", JOptionPane.ERROR_MESSAGE);
                vista.getPaneleliminar().setTxtCodigo("");
                return;
            }

            // Intentar eliminar
            boolean resultado = veterinarioDAO.eliminarVeterinario(codVeterinario);
            if (resultado) {
                JOptionPane.showMessageDialog(null, "El veterinario fue eliminado");
                vista.getPaneleliminar().setTxtCodigo("");
                listarVeterinario(); //actualizar tu tabla
            } else {
                JOptionPane.showMessageDialog(null, "No se pudo eliminar", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "no existe el código que ha digitado", "Error", JOptionPane.ERROR_MESSAGE);
        }

        vista.getPaneleliminar().setTxtCodigo("");
    }

}
