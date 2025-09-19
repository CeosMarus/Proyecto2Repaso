package app.dao;

import app.db.Conexion;
import app.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // INSERT: devuelve id generado
    public int insertar(Usuario u) throws SQLException {
        String sql = "INSERT INTO Usuario (username, nombre, password, rol, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRol());
            ps.setInt(5, u.getEstado());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    u.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // UPDATE: actualiza usuario
    public boolean actualizar(Usuario u) throws SQLException {
        String sql = "UPDATE Usuario SET username=?, nombre=?, password=?, rol=?, estado=? WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getUsername());
            ps.setString(2, u.getNombre());
            ps.setString(3, u.getPassword());
            ps.setString(4, u.getRol());
            ps.setInt(5, u.getEstado());
            ps.setInt(6, u.getId());

            return ps.executeUpdate() > 0;
        }
    }

    // DELETE: eliminar usuario
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Usuario WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // Listar todos los usuarios
    public List<Usuario> listar() throws SQLException {
        String sql = "SELECT id, username, nombre, password, rol, estado FROM Usuario ORDER BY id DESC";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Usuario(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("nombre"),
                        rs.getString("password"),
                        rs.getString("rol"),
                        rs.getInt("estado")
                ));
            }
        }
        return lista;
    }

    // Buscar usuario por nombre o username
    public List<Usuario> buscarPorNombre(String texto) throws SQLException {
        String sql = "SELECT id, username, nombre, password, rol, estado FROM Usuario " +
                "WHERE username LIKE ? OR nombre LIKE ? ORDER BY id DESC";
        List<Usuario> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + texto + "%");
            ps.setString(2, "%" + texto + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("nombre"),
                            rs.getString("password"),
                            rs.getString("rol"),
                            rs.getInt("estado")
                    ));
                }
            }
        }
        return lista;
    }

    // Buscar usuario por ID
    public Usuario buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, username, nombre, password, rol, estado FROM Usuario WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("nombre"),
                            rs.getString("password"),
                            rs.getString("rol"),
                            rs.getInt("estado")
                    );
                }
            }
        }
        return null;
    }

    public Usuario buscarPorUsername(String username) throws SQLException {
        String sql = "SELECT * FROM Usuario WHERE username=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("nombre"),
                            rs.getString("password"),
                            rs.getString("rol"),
                            rs.getInt("estado")
                    );
                }
            }
        }
        return null;
    }

}
