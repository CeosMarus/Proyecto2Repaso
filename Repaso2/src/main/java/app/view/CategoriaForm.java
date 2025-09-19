package app.view;

import app.dao.CategoriaDAO;
import app.model.Categoria;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CategoriaForm {
    private JPanel panelPrincipal;
    private JTextField txtNombre;
    private JComboBox<String> cboEstado;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnSalir;
    private JTextField txtBuscar;
    private JTable tblCategorias;

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Estado"}, 0
    );
    private Integer selectedId = null;

    public CategoriaForm() {
        panelPrincipal.setPreferredSize(new Dimension(700, 500));

        tblCategorias.setModel(model);
        tblCategorias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Combo Estado
        cboEstado.addItem("Activo");
        cboEstado.addItem("Inactivo");

        // Botones
        btnGuardar.addActionListener(e -> onGuardar());
        btnActualizar.addActionListener(e -> onActualizar());
        btnEliminar.addActionListener(e -> onEliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnSalir.addActionListener(e -> System.exit(0));

        // Selección de tabla
        tblCategorias.getSelectionModel().addListSelectionListener(this::onTableSelection);

        // Búsqueda en tiempo real
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { buscar(); }
            public void removeUpdate(DocumentEvent e) { buscar(); }
            public void changedUpdate(DocumentEvent e) { buscar(); }
            private void buscar() { cargarTabla(txtBuscar.getText().trim()); }
        });

        // Cargar tabla al iniciar
        cargarTabla("");
    }

    private void cargarTabla(String filtro) {
        try {
            List<Categoria> lista = filtro.isEmpty() ? categoriaDAO.listar() : categoriaDAO.buscarPorNombre(filtro);
            model.setRowCount(0);
            for (Categoria c : lista) {
                model.addRow(new Object[]{
                        c.getId(),
                        c.getNombre(),
                        c.getEstado() == 1 ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onTableSelection(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = tblCategorias.getSelectedRow();
        if (row == -1) {
            selectedId = null;
            return;
        }

        selectedId = (Integer) model.getValueAt(row, 0);
        txtNombre.setText((String) model.getValueAt(row, 1));
        cboEstado.setSelectedIndex(model.getValueAt(row, 2).equals("Activo") ? 0 : 1);
    }

    private void onGuardar() {
        String nombre = txtNombre.getText().trim();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "El campo Nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        try {
            Categoria c = new Categoria(nombre, estado);
            categoriaDAO.insertar(c);
            JOptionPane.showMessageDialog(panelPrincipal, "Categoría guardada correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla("");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onActualizar() {
        if (selectedId == null) return;

        String nombre = txtNombre.getText().trim();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "El campo Nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        try {
            Categoria c = new Categoria(selectedId, nombre, estado);
            if (categoriaDAO.actualizar(c)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Categoría actualizada correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onEliminar() {
        if (selectedId == null) return;

        int r = JOptionPane.showConfirmDialog(panelPrincipal,
                "¿Está seguro que desea eliminar la categoría seleccionada?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;

        try {
            if (categoriaDAO.eliminar(selectedId)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Categoría eliminada correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        cboEstado.setSelectedIndex(0);
        tblCategorias.clearSelection();
        selectedId = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Gestión de Categorías");
            f.setContentPane(new CategoriaForm().panelPrincipal);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
