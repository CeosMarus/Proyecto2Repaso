package app.view;

import app.dao.AutorDAO;
import app.model.Autor;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AutorForm extends JFrame {
    private JTextField txtNombre;
    private JTextField txtBiografia;
    private JComboBox<String> cboEstado;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JTextField txtBuscar;
    private JTable tblAutores;
    private JButton btnSalir;
    public JPanel panelPrincipal;
    private JButton btnCargar;

    private final AutorDAO autorDAO = new AutorDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Biografía", "Estado"}, 0
    );
    private Integer selectedId = null;

    public AutorForm() {
        // Configuración del JFrame
        setTitle("Gestión de Autores");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Se cierra solo esta ventana
        setLocationRelativeTo(null);
        setContentPane(panelPrincipal);

        // Config panel principal
        panelPrincipal.setPreferredSize(new Dimension(900, 600));

        tblAutores.setModel(model);
        tblAutores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Combo estado
        cboEstado.addItem("Activo");
        cboEstado.addItem("Inactivo");

        // Listeners botones
        btnGuardar.addActionListener(e -> onGuardar());
        btnActualizar.addActionListener(e -> onActualizar());
        btnEliminar.addActionListener(e -> onEliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        // Listener selección de tabla
        tblAutores.getSelectionModel().addListSelectionListener(this::onTableSelection);

        // Listener búsqueda en tiempo real
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { buscar(); }
            public void removeUpdate(DocumentEvent e) { buscar(); }
            public void changedUpdate(DocumentEvent e) { buscar(); }

            private void buscar() {
                String texto = txtBuscar.getText().trim();
                try {
                    List<Autor> lista = texto.isEmpty() ? autorDAO.listar() : autorDAO.buscarPorNombre(texto);
                    model.setRowCount(0);
                    for (Autor a : lista) {
                        model.addRow(new Object[]{
                                a.getId(),
                                a.getNombre(),
                                a.getBiografia(),
                                a.getEstado() == 1 ? "Activo" : "Inactivo"
                        });
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        // Cargar datos al iniciar
        cargarTabla();
        btnCargar.addActionListener(e -> cargarTabla());
    }

    private void onTableSelection(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = tblAutores.getSelectedRow();
        if (row == -1) {
            selectedId = null;
            return;
        }

        selectedId = (Integer) model.getValueAt(row, 0);
        txtNombre.setText((String) model.getValueAt(row, 1));
        txtBiografia.setText((String) model.getValueAt(row, 2));
        cboEstado.setSelectedIndex(model.getValueAt(row, 3).equals("Activo") ? 0 : 1);
    }

    private void onGuardar() {
        String nombre = txtNombre.getText().trim();
        String bio = txtBiografia.getText().trim();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "El campo Nombre es obligatorio",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        try {
            Autor a = new Autor(nombre, bio, estado);
            autorDAO.insertar(a);
            JOptionPane.showMessageDialog(panelPrincipal, "Autor guardado correctamente",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onActualizar() {
        if (selectedId == null) return;

        String nombre = txtNombre.getText().trim();
        String bio = txtBiografia.getText().trim();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "El campo Nombre es obligatorio",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        try {
            Autor a = new Autor(selectedId, nombre, bio, estado);
            if (autorDAO.actualizar(a)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Autor actualizado correctamente",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onEliminar() {
        if (selectedId == null) return;

        int r = JOptionPane.showConfirmDialog(panelPrincipal,
                "¿Está seguro que desea eliminar el autor seleccionado?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;

        try {
            if (autorDAO.eliminar(selectedId)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Autor eliminado correctamente",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtBiografia.setText("");
        cboEstado.setSelectedIndex(0);
        tblAutores.clearSelection();
        selectedId = null;
    }

    private void cargarTabla() {
        try {
            List<Autor> lista = autorDAO.listar();
            model.setRowCount(0);
            for (Autor a : lista) {
                model.addRow(new Object[]{
                        a.getId(),
                        a.getNombre(),
                        a.getBiografia(),
                        a.getEstado() == 1 ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
    public JPanel getPanel(){
        return panelPrincipal;
    }
}
