package app.view;

import app.dao.AutorDAO;
import app.dao.CategoriaDAO;
import app.dao.LibroDAO;
import app.model.Autor;
import app.model.Categoria;
import app.model.ComboItem;
import app.model.LibroConAutor;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LibroForm extends JFrame {  // ✅ Ahora hereda de JFrame
    private JTextField txtTitulo;
    private JTextField txtAnio;
    private JComboBox<ComboItem> cboAutor;
    private JComboBox<ComboItem> cboCategoria;
    private JComboBox<String> cboEstado;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnSalir;
    private JTextField txtBuscar;
    private JTable tblLibros;
    private JPanel panelPrincipal;

    private final LibroDAO libroDAO = new LibroDAO();
    private final AutorDAO autorDAO = new AutorDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "Año", "Autor", "Categoría", "Estado"}, 0
    );

    private Integer selectedId = null;

    public LibroForm() {
        setTitle("Gestión de Libros");   // ✅ título de ventana
        setContentPane(panelPrincipal);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // ✅ cierra solo esta ventana
        setSize(1000, 600);
        setLocationRelativeTo(null);

        tblLibros.setModel(model);
        tblLibros.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        cboEstado.addItem("Activo");
        cboEstado.addItem("Inactivo");

        btnGuardar.addActionListener(e -> onGuardar());
        btnActualizar.addActionListener(e -> onActualizar());
        btnEliminar.addActionListener(e -> onEliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnSalir.addActionListener(e -> dispose()); // ✅ cerrar solo este form

        tblLibros.getSelectionModel().addListSelectionListener(this::onTableSelection);

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { buscar(); }
            public void removeUpdate(DocumentEvent e) { buscar(); }
            public void changedUpdate(DocumentEvent e) { buscar(); }
            private void buscar() { cargarTabla(txtBuscar.getText().trim()); }
        });

        cargarAutores();
        cargarCategorias();
        cargarTabla("");
    }

    private void cargarAutores() {
        try {
            cboAutor.removeAllItems();
            List<Autor> lista = autorDAO.listar();
            for (Autor a : lista) {
                if (a.getEstado() == 1) {
                    cboAutor.addItem(new ComboItem(a.getId(), a.getNombre()));
                }
            }
            if (cboAutor.getItemCount() > 0) cboAutor.setSelectedIndex(0);
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void cargarCategorias() {
        try {
            cboCategoria.removeAllItems();
            List<Categoria> lista = categoriaDAO.listar();
            for (Categoria c : lista) {
                if (c.getEstado() == 1) {
                    cboCategoria.addItem(new ComboItem(c.getId(), c.getNombre()));
                }
            }
            if (cboCategoria.getItemCount() > 0) cboCategoria.setSelectedIndex(0);
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void cargarTabla(String filtro) {
        try {
            List<LibroConAutor> lista = libroDAO.listarConAutor();
            model.setRowCount(0);
            for (LibroConAutor l : lista) {
                if (!filtro.isEmpty() && !l.getNombre().toLowerCase().contains(filtro.toLowerCase())) continue;

                model.addRow(new Object[]{
                        l.getId(),
                        l.getNombre(),
                        l.getAnio(),
                        l.getAutorNombre(),
                        l.getCategoriaNombre(),
                        l.getEstado() == 1 ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void onTableSelection(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = tblLibros.getSelectedRow();
        if (row == -1) {
            selectedId = null;
            return;
        }

        selectedId = (Integer) model.getValueAt(row, 0);
        txtTitulo.setText((String) model.getValueAt(row, 1));
        txtAnio.setText(String.valueOf(model.getValueAt(row, 2)));

        seleccionarComboPorNombre(cboAutor, (String) model.getValueAt(row, 3));
        seleccionarComboPorNombre(cboCategoria, (String) model.getValueAt(row, 4));

        cboEstado.setSelectedIndex(model.getValueAt(row, 5).equals("Activo") ? 0 : 1);
    }

    private void seleccionarComboPorNombre(JComboBox<ComboItem> combo, String nombre) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem item = combo.getItemAt(i);
            if (item.getLabel().equals(nombre)) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onGuardar() {
        try {
            String nombre = txtTitulo.getText().trim();
            int anio = txtAnio.getText().isEmpty() ? 0 : Integer.parseInt(txtAnio.getText().trim());
            ComboItem autorItem = (ComboItem) cboAutor.getSelectedItem();
            ComboItem categoriaItem = (ComboItem) cboCategoria.getSelectedItem();
            int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

            if (nombre.isEmpty() || autorItem == null || categoriaItem == null) {
                JOptionPane.showMessageDialog(panelPrincipal, "Campos obligatorios incompletos", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            libroDAO.insertar(new app.model.Libro(nombre, anio, autorItem.getId(), categoriaItem.getId(), estado));
            JOptionPane.showMessageDialog(panelPrincipal, "Libro guardado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla("");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(panelPrincipal, "El año debe ser numérico", "Validación", JOptionPane.WARNING_MESSAGE);
            txtAnio.requestFocus();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void onActualizar() {
        if (selectedId == null) return;
        try {
            String nombre = txtTitulo.getText().trim();
            int anio = txtAnio.getText().isEmpty() ? 0 : Integer.parseInt(txtAnio.getText().trim());
            ComboItem autorItem = (ComboItem) cboAutor.getSelectedItem();
            ComboItem categoriaItem = (ComboItem) cboCategoria.getSelectedItem();
            int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

            if (nombre.isEmpty() || autorItem == null || categoriaItem == null) {
                JOptionPane.showMessageDialog(panelPrincipal, "Campos obligatorios incompletos", "Validación", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (libroDAO.actualizar(new app.model.Libro(selectedId, nombre, anio, autorItem.getId(), categoriaItem.getId(), estado))) {
                JOptionPane.showMessageDialog(panelPrincipal, "Libro actualizado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla("");
            }
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(panelPrincipal, "El año debe ser numérico", "Validación", JOptionPane.WARNING_MESSAGE);
            txtAnio.requestFocus();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void onEliminar() {
        if (selectedId == null) return;
        int r = JOptionPane.showConfirmDialog(panelPrincipal, "¿Desea eliminar el libro seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;

        try {
            if (libroDAO.eliminar(selectedId)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Libro eliminado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla("");
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void limpiarFormulario() {
        txtTitulo.setText("");
        txtAnio.setText("");
        if (cboAutor.getItemCount() > 0) cboAutor.setSelectedIndex(0);
        if (cboCategoria.getItemCount() > 0) cboCategoria.setSelectedIndex(0);
        cboEstado.setSelectedIndex(0);
        tblLibros.clearSelection();
        selectedId = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibroForm().setVisible(true)); // ✅ simplificado
    }

    public JPanel getPanel() {
        return panelPrincipal;
    }
}
