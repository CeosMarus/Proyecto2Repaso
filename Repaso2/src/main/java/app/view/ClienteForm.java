package app.view;

import app.dao.ClienteDAO;
import app.model.Cliente;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClienteForm {
    private JTextField txtNombre;
    private JTextField txtNit;
    private JTextField txtTelefono;
    private JTextField txtEstado;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnSalir;
    private JTextField txtBuscar;
    private JTable tblClientes;
    private JPanel panelPrincipal;

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nombre", "NIT", "Teléfono", "Estado"}, 0
    );
    private Integer selectedId = null;

    public ClienteForm() {
        panelPrincipal.setPreferredSize(new Dimension(800, 500));

        tblClientes.setModel(model);
        tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        btnGuardar.addActionListener(e -> onGuardar());
        btnActualizar.addActionListener(e -> onActualizar());
        btnEliminar.addActionListener(e -> onEliminar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnSalir.addActionListener(e -> cerrarVentana());

        tblClientes.getSelectionModel().addListSelectionListener(this::onTableSelection);

        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { buscar(); }
            public void removeUpdate(DocumentEvent e) { buscar(); }
            public void changedUpdate(DocumentEvent e) { buscar(); }

            private void buscar() {
                cargarTabla(txtBuscar.getText().trim());
            }
        });

        cargarTabla("");
    }

    private void cargarTabla(String filtro) {
        try {
            List<Cliente> lista = filtro.isEmpty() ? clienteDAO.listar() : clienteDAO.buscarPorNombre(filtro);
            model.setRowCount(0);
            for (Cliente c : lista) {
                model.addRow(new Object[]{
                        c.getId(),
                        c.getNombre(),
                        c.getNit(),
                        c.getTelefono(),
                        c.getEstado() == 1 ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onTableSelection(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = tblClientes.getSelectedRow();
        if (row == -1) {
            selectedId = null;
            return;
        }

        selectedId = (Integer) model.getValueAt(row, 0);
        txtNombre.setText((String) model.getValueAt(row, 1));
        txtNit.setText((String) model.getValueAt(row, 2));
        txtTelefono.setText((String) model.getValueAt(row, 3));
        txtEstado.setText((String) model.getValueAt(row, 4));
    }

    private void onGuardar() {
        String nombre = txtNombre.getText().trim();
        String nit = txtNit.getText().trim();
        String telefono = txtTelefono.getText().trim();
        int estado = 1;

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "El nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        try {
            Cliente c = new Cliente(nombre, nit, telefono, estado);
            clienteDAO.insertar(c);
            JOptionPane.showMessageDialog(panelPrincipal, "Cliente guardado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla("");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onActualizar() {
        if (selectedId == null) return;

        String nombre = txtNombre.getText().trim();
        String nit = txtNit.getText().trim();
        String telefono = txtTelefono.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "El nombre es obligatorio", "Validación", JOptionPane.WARNING_MESSAGE);
            txtNombre.requestFocus();
            return;
        }

        try {
            int estado = txtEstado.getText().equals("Activo") ? 1 : 0;
            Cliente c = new Cliente(selectedId, nombre, nit, telefono, estado);
            if (clienteDAO.actualizar(c)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Cliente actualizado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarTabla("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onEliminar() {
        if (selectedId == null) return;

        int r = JOptionPane.showConfirmDialog(panelPrincipal, "¿Desea eliminar el cliente seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;

        try {
            if (clienteDAO.eliminar(selectedId)) {
                JOptionPane.showMessageDialog(panelPrincipal, "Cliente eliminado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                limpiarFormulario();
                cargarTabla("");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        txtNombre.setText("");
        txtNit.setText("");
        txtTelefono.setText("");
        txtEstado.setText("");
        tblClientes.clearSelection();
        selectedId = null;
    }

    private void cerrarVentana() {
        SwingUtilities.getWindowAncestor(panelPrincipal).dispose();
    }

    // 🔹 Método para abrir este formulario como ventana independiente
    public void mostrar() {
        JFrame f = new JFrame("Gestión de Clientes");
        f.setContentPane(this.panelPrincipal);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ClienteForm().mostrar());
    }

    public JPanel getPanel() {
        return panelPrincipal;
    }
}
