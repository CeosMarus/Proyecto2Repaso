package app.dao;

import app.db.Conexion;
import app.model.Libro;
import app.model.LibroConAutor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LibroDAO {

    // INSERT
    public int insertar(Libro l) throws SQLException {
        String sql = "INSERT INTO libro (nombre, anio, idAutor, idCategoria, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, l.getNombre());
            ps.setInt(2, l.getAnio());
            ps.setInt(3, l.getIdAutor());
            ps.setInt(4, l.getIdCategoria());
            ps.setInt(5, l.getEstado());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    l.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    // UPDATE
    public boolean actualizar(Libro l) throws SQLException {
        String sql = "UPDATE libro SET nombre=?, anio=?, idAutor=?, idCategoria=?, estado=? WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, l.getNombre());
            ps.setInt(2, l.getAnio());
            ps.setInt(3, l.getIdAutor());
            ps.setInt(4, l.getIdCategoria());
            ps.setInt(5, l.getEstado());
            ps.setInt(6, l.getId());

            return ps.executeUpdate() > 0;
        }
    }
    public List<Libro> listar() throws SQLException {
        String sql = "SELECT id, nombre, anio, idAutor, idCategoria, estado FROM libro ORDER BY id DESC";
        List<Libro> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Libro(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("anio"),
                        rs.getInt("idAutor"),
                        rs.getInt("idCategoria"),
                        rs.getInt("estado")
                ));
            }
        }
        return lista;
    }

    // DELETE
    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM libro WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // SELECT POR ID
    public Libro buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, nombre, anio, idAutor, idCategoria, estado FROM libro WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Libro(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("anio"),
                            rs.getInt("idAutor"),
                            rs.getInt("idCategoria"),
                            rs.getInt("estado")
                    );
                }
            }
        }
        return null;
    }

    // LISTAR CON JOIN AUTOR + CATEGORIA
    public List<LibroConAutor> listarConAutor() throws SQLException {
        String sql = """
                SELECT l.id, l.nombre, l.anio,
                       a.nombre AS autorNombre,
                       c.nombre AS categoriaNombre,
                       l.estado
                FROM libro l
                JOIN autor a ON a.id = l.idAutor
                JOIN categoria c ON c.id = l.idCategoria
                ORDER BY l.id DESC
                """;

        List<LibroConAutor> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new LibroConAutor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getInt("anio"),
                        rs.getString("autorNombre"),
                        rs.getString("categoriaNombre"),
                        rs.getInt("estado")
                ));
            }
        }
        return lista;
    }
}
