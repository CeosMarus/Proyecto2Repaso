package app.view;

import app.dao.ClienteDAO;
import app.dao.LibroDAO;
import app.dao.PrestamoDAO;
import app.model.Cliente;
import app.model.ComboItem;
import app.model.Libro;
import app.model.Prestamo;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class PrestamoForm {
    private JPanel panelPrincipal;
    private JComboBox<ComboItem> cboCliente;
    private JComboBox<ComboItem> cboLibro;
    private JComboBox<String> cboEstado;
    private JTable tblPrestamos;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnDevolver;
    private JButton btnLimpiar;
    private JButton btnSalir;

    private final PrestamoDAO prestamoDAO = new PrestamoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final LibroDAO libroDAO = new LibroDAO();

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Cliente", "Libro", "Fecha", "Estado"}, 0
    );
    private Integer selectedId = null;

    public PrestamoForm() {
        panelPrincipal.setPreferredSize(new Dimension(900, 600));
        tblPrestamos.setModel(model);
        tblPrestamos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        cboEstado.addItem("Activo");
        cboEstado.addItem("Devuelto");

        btnGuardar.addActionListener(e -> onGuardar());
        btnActualizar.addActionListener(e -> onActualizar());
        btnDevolver.addActionListener(e -> onDevolver());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnSalir.addActionListener(e -> {
            JFrame f = (JFrame) SwingUtilities.getWindowAncestor(panelPrincipal);
            f.dispose(); // cerramos solo este form
        });

        tblPrestamos.getSelectionModel().addListSelectionListener(this::onTableSelection);

        cargarClientes();
        cargarLibros();
        cargarTabla();
    }

    private void cargarClientes() {
        try {
            cboCliente.removeAllItems();
            List<Cliente> lista = clienteDAO.listar();
            for (Cliente c : lista) {
                if (c.getEstado() == 1) {
                    cboCliente.addItem(new ComboItem(c.getId(), c.getNombre()));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void cargarLibros() {
        try {
            cboLibro.removeAllItems();
            List<Libro> lista = libroDAO.listar();
            for (Libro l : lista) {
                // Solo libros activos y que no estén prestados
                if (l.getEstado() == 1 && !prestamoDAO.isLibroPrestado(l.getId())) {
                    cboLibro.addItem(new ComboItem(l.getId(), l.getNombre()));
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void cargarTabla() {
        try {
            List<Prestamo> lista = prestamoDAO.listar();
            model.setRowCount(0);
            for (Prestamo p : lista) {
                Cliente c = clienteDAO.buscarPorId(p.getIdCliente());
                Libro l = libroDAO.buscarPorId(p.getIdLibro());
                model.addRow(new Object[]{
                        p.getId(),
                        c != null ? c.getNombre() : "",
                        l != null ? l.getNombre() : "",
                        p.getFecha(),
                        p.getEstado() == 1 ? "Activo" : "Devuelto"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onTableSelection(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = tblPrestamos.getSelectedRow();
        if (row == -1) {
            selectedId = null;
            return;
        }

        selectedId = (Integer) model.getValueAt(row, 0);
        seleccionarItemCombo(cboCliente, (String) model.getValueAt(row, 1));
        seleccionarItemCombo(cboLibro, (String) model.getValueAt(row, 2));
        cboEstado.setSelectedIndex(model.getValueAt(row, 4).equals("Activo") ? 0 : 1);
    }

    private void seleccionarItemCombo(JComboBox<ComboItem> combo, String nombre) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            ComboItem item = combo.getItemAt(i);
            if (item.getLabel().equals(nombre)) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    private void onGuardar() {
        ComboItem clienteItem = (ComboItem) cboCliente.getSelectedItem();
        ComboItem libroItem = (ComboItem) cboLibro.getSelectedItem();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (clienteItem == null || libroItem == null) {
            JOptionPane.showMessageDialog(panelPrincipal,
                    "Debe seleccionar cliente y libro",
                    "Validación",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Prestamo p = new Prestamo(clienteItem.getId(), libroItem.getId(), new Date(), estado);
            prestamoDAO.insertar(p);
            JOptionPane.showMessageDialog(panelPrincipal, "Préstamo registrado correctamente",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarLibros();
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(panelPrincipal, "Error al guardar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onActualizar() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(panelPrincipal, "Debe seleccionar un préstamo",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Prestamo p = prestamoDAO.buscarPorId(selectedId);
            if (p != null && p.getEstado() == 1) {
                prestamoDAO.devolver(p.getId());
                JOptionPane.showMessageDialog(panelPrincipal, "Préstamo actualizado a devuelto correctamente",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarLibros();
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(panelPrincipal, "El préstamo ya está devuelto",
                        "Información", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(panelPrincipal, "Error al actualizar: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void onDevolver() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(panelPrincipal, "Debe seleccionar un préstamo",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Prestamo p = prestamoDAO.buscarPorId(selectedId);
            if (p != null && p.getEstado() == 1) {
                prestamoDAO.devolver(p.getId());
                JOptionPane.showMessageDialog(panelPrincipal, "Préstamo devuelto correctamente",
                        "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarLibros();
                cargarTabla();
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        cboCliente.setSelectedIndex(-1);
        cboLibro.setSelectedIndex(-1);
        cboEstado.setSelectedIndex(0);
        tblPrestamos.clearSelection();
        selectedId = null;
    }

    public JPanel getPanel() {
        return panelPrincipal;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Gestión de Préstamos");
            f.setContentPane(new PrestamoForm().panelPrincipal);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }


}
