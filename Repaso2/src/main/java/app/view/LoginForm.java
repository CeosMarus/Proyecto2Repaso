package app.view;

import app.dao.UsuarioDAO;
import app.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginForm extends JFrame {
    private JPanel panelLogin;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnIngresar;
    private JButton btnSalir;

    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public LoginForm() {
        setTitle("Iniciar Sesión");
        setContentPane(panelLogin);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 200);
        setLocationRelativeTo(null);

        btnIngresar.addActionListener(e -> autenticar());
        btnSalir.addActionListener(e -> System.exit(0));
    }

    private void autenticar() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese usuario y contraseña",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Usuario u = usuarioDAO.buscarPorUsername(username);
            if (u != null && BCrypt.checkpw(password, u.getPassword())) {
                JOptionPane.showMessageDialog(this, "Bienvenido " + u.getNombre());
                new MainMenuForm(u).setVisible(true);
                dispose(); // Cierra login
            } else {
                JOptionPane.showMessageDialog(this, "Credenciales inválidas",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error en la base de datos",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new LoginForm().setVisible(true);
    }
}