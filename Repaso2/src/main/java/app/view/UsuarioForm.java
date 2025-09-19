package app.view;

import app.dao.UsuarioDAO;
import app.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UsuarioForm {
    private JPanel panelPrincipal;
    private JTextField txtNombreUsuario;
    private JTextField txtNombreCompleto;
    private JPasswordField txtContrasena;
    private JPasswordField txtConfirmarContrasena;
    private JComboBox<String> cboRol;
    private JComboBox<String> cboEstado;
    private JButton btnGuardar;
    private JButton btnActualizar;
    private JButton btnEliminar;
    private JButton btnLimpiar;
    private JButton btnSalir;
    private JTable tblUsuarios;
    private JTextField txtBuscar;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Usuario", "Nombre Completo", "Rol", "Estado"}, 0
    );
    private Integer selectedId = null;

    public UsuarioForm() {
        panelPrincipal.setPreferredSize(new Dimension(800, 500));

        tblUsuarios.setModel(model);
        tblUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Combo Rol
        cboRol.addItem("ADMIN");
        cboRol.addItem("OPERADOR");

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
        tblUsuarios.getSelectionModel().addListSelectionListener(this::onTableSelection);

        // Búsqueda en tiempo real
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { buscar(); }
            public void removeUpdate(DocumentEvent e) { buscar(); }
            public void changedUpdate(DocumentEvent e) { buscar(); }

            private void buscar() {
                String texto = txtBuscar.getText().trim();
                cargarTabla(texto);
            }
        });

        // Cargar tabla al iniciar
        cargarTabla("");
    }

    private void cargarTabla(String filtro) {
        try {
            List<Usuario> lista = filtro.isEmpty() ? usuarioDAO.listar() : usuarioDAO.buscarPorNombre(filtro);
            model.setRowCount(0);
            for (Usuario u : lista) {
                model.addRow(new Object[]{
                        u.getId(),
                        u.getUsername(),   // ✅ corregido
                        u.getNombre(),     // ✅ corregido
                        u.getRol(),
                        u.getEstado() == 1 ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onTableSelection(ListSelectionEvent e) {
        if (e.getValueIsAdjusting()) return;
        int row = tblUsuarios.getSelectedRow();
        if (row == -1) {
            selectedId = null;
            return;
        }

        selectedId = (Integer) model.getValueAt(row, 0);
        txtNombreUsuario.setText((String) model.getValueAt(row, 1));
        txtNombreCompleto.setText((String) model.getValueAt(row, 2));
        cboRol.setSelectedItem(model.getValueAt(row, 3));
        cboEstado.setSelectedIndex(model.getValueAt(row, 4).equals("Activo") ? 0 : 1);

        // Limpiar contraseñas al seleccionar
        txtContrasena.setText("");
        txtConfirmarContrasena.setText("");
    }

    private void onGuardar() {
        String nombreUsuario = txtNombreUsuario.getText().trim();
        String nombreCompleto = txtNombreCompleto.getText().trim();
        String pass1 = new String(txtContrasena.getPassword());
        String pass2 = new String(txtConfirmarContrasena.getPassword());
        String rol = cboRol.getSelectedItem().toString();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (nombreUsuario.isEmpty() || nombreCompleto.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "Todos los campos son obligatorios", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!pass1.equals(pass2)) {
            JOptionPane.showMessageDialog(panelPrincipal, "Las contraseñas no coinciden", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Generar hash con BCrypt
        String hash = BCrypt.hashpw(pass1, BCrypt.gensalt());

        try {
            Usuario u = new Usuario(nombreUsuario, nombreCompleto, hash, rol, estado);
            usuarioDAO.insertar(u);
            JOptionPane.showMessageDialog(panelPrincipal, "Usuario guardado correctamente", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla("");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onActualizar() {
        if (selectedId == null) return;

        String username = txtNombreUsuario.getText().trim();
        String nombre = txtNombreCompleto.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        String confirmarContrasena = new String(txtConfirmarContrasena.getPassword());
        String rol = (String) cboRol.getSelectedItem();
        int estado = cboEstado.getSelectedIndex() == 0 ? 1 : 0;

        if (username.isEmpty() || nombre.isEmpty()) {
            JOptionPane.showMessageDialog(panelPrincipal, "Nombre de usuario y nombre completo son obligatorios",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!contrasena.isEmpty() && !contrasena.equals(confirmarContrasena)) {
            JOptionPane.showMessageDialog(panelPrincipal, "Las contraseñas no coinciden",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            String hash = contrasena.isEmpty()
                    ? usuarioDAO.buscarPorId(selectedId).getPassword()   // ✅ usamos getPassword()
                    : BCrypt.hashpw(contrasena, BCrypt.gensalt());

            Usuario u = new Usuario(selectedId, username, nombre, hash, rol, estado);
            usuarioDAO.actualizar(u);
            JOptionPane.showMessageDialog(panelPrincipal, "Usuario actualizado correctamente",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla("");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void onEliminar() {
        if (selectedId == null) return;

        int r = JOptionPane.showConfirmDialog(panelPrincipal,
                "¿Está seguro que desea eliminar el usuario seleccionado?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;

        try {
            usuarioDAO.eliminar(selectedId);
            JOptionPane.showMessageDialog(panelPrincipal, "Usuario eliminado correctamente",
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            cargarTabla("");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void limpiarFormulario() {
        txtNombreUsuario.setText("");
        txtNombreCompleto.setText("");
        txtContrasena.setText("");
        txtConfirmarContrasena.setText("");
        cboRol.setSelectedIndex(0);
        cboEstado.setSelectedIndex(0);
        tblUsuarios.clearSelection();
        selectedId = null;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Gestión de Usuarios");
            f.setContentPane(new UsuarioForm().panelPrincipal);
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    public JPanel getPanel() {
        return panelPrincipal;
    }
}
