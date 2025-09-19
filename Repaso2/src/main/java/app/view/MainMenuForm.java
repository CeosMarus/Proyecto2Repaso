package app.view;

import app.model.Usuario;

import javax.swing.*;
import java.awt.*;

public class MainMenuForm extends JFrame {
    private JPanel panelPrincipal;
    private JButton btnAutor;
    private JButton btnLibro;
    private JButton btnCliente;
    private JButton btnPrestamo;
    private JButton btnUsuario;
    private JButton btnReportePrestamos;
    private JButton btnCerrarSesion;

    private Usuario usuario;

    // Constructor que recibe el usuario
    public MainMenuForm(Usuario usuario) {
        this.usuario = usuario;

        panelPrincipal = new JPanel();
        panelPrincipal.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Crear botones
        btnAutor = new JButton("Autores");
        btnLibro = new JButton("Libros");
        btnCliente = new JButton("Clientes");
        btnPrestamo = new JButton("Préstamos");
        btnUsuario = new JButton("Usuarios");
        btnReportePrestamos = new JButton("Reporte Préstamos");
        btnCerrarSesion = new JButton("Cerrar Sesión");

        // Agregar botones al panel
        gbc.gridx = 0; gbc.gridy = 0; panelPrincipal.add(btnAutor, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panelPrincipal.add(btnLibro, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panelPrincipal.add(btnCliente, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panelPrincipal.add(btnPrestamo, gbc);
        gbc.gridx = 0; gbc.gridy = 4; panelPrincipal.add(btnUsuario, gbc);
        gbc.gridx = 0; gbc.gridy = 5; panelPrincipal.add(btnReportePrestamos, gbc);
        gbc.gridx = 0; gbc.gridy = 6; panelPrincipal.add(btnCerrarSesion, gbc);

        // Configuración JFrame
        this.setContentPane(panelPrincipal);
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.pack();
        this.setLocationRelativeTo(null);

        // Acciones de los botones
        btnAutor.addActionListener(e -> abrirAutorForm());
        btnLibro.addActionListener(e -> abrirLibroForm());
        btnCliente.addActionListener(e -> abrirClienteForm());
        btnPrestamo.addActionListener(e -> abrirPrestamoForm());
        btnUsuario.addActionListener(e -> abrirUsuarioForm());
        //btnReportePrestamos.addActionListener(e -> abrirReportePrestamos());
        btnCerrarSesion.addActionListener(e -> this.dispose());
    }

    // Constructor vacío
    public MainMenuForm() {
        this(null);
    }

    private void abrirAutorForm() {
        JFrame f = new JFrame("Gestión de Autores");
        f.setContentPane(new AutorForm().getPanel());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    private void abrirLibroForm() {
        JFrame f = new JFrame("Gestión de Libros");
        f.setContentPane(new LibroForm().getPanel());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    private void abrirClienteForm() {
        JFrame f = new JFrame("Gestión de Clientes");
        f.setContentPane(new ClienteForm().getPanel());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    private void abrirPrestamoForm() {
        JFrame f = new JFrame("Gestión de Préstamos");
        f.setContentPane(new PrestamoForm().getPanel());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    private void abrirUsuarioForm() {
        JFrame f = new JFrame("Gestión de Usuarios");
        f.setContentPane(new UsuarioForm().getPanel());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }

    /*private void abrirReportePrestamos() {
        JFrame f = new JFrame("Reporte de Préstamos");
        f.setContentPane(new ReportePrestamosForm().getPanel());
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.pack();
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }*/

    public JPanel getPanel() {
        return panelPrincipal;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainMenuForm().setVisible(true);
        });
    }
}