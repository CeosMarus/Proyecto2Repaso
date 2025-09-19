package app.dao;

import app.db.Conexion;
import app.model.Prestamo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PrestamoDAO {

    public int insertar(Prestamo p) throws SQLException {
        if (isLibroPrestado(p.getIdLibro())) {
            throw new SQLException("El libro ya está prestado actualmente.");
        }

        String sql = "INSERT INTO Prestamo (idCliente, idLibro, fecha, estado) VALUES (?, ?, ?, ?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, p.getIdCliente());
            ps.setInt(2, p.getIdLibro());
            ps.setDate(3, new java.sql.Date(p.getFecha().getTime()));
            ps.setInt(4, p.getEstado());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    int id = rs.getInt(1);
                    p.setId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean devolver(int id) throws SQLException {
        String sql = "UPDATE Prestamo SET estado=0 WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Prestamo WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Prestamo buscarPorId(int id) throws SQLException {
        String sql = "SELECT id, idCliente, idLibro, fecha, estado FROM Prestamo WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapPrestamo(rs);
            }
        }
        return null;
    }

    public List<Prestamo> listar() throws SQLException {
        String sql = "SELECT id, idCliente, idLibro, fecha, estado FROM Prestamo ORDER BY id DESC";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapPrestamo(rs));
        }
        return lista;
    }

    public List<Prestamo> listarActivos() throws SQLException {
        String sql = "SELECT id, idCliente, idLibro, fecha, estado FROM Prestamo WHERE estado=1 ORDER BY id DESC";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapPrestamo(rs));
        }
        return lista;
    }

    public List<Prestamo> listarPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT id, idCliente, idLibro, fecha, estado FROM Prestamo WHERE estado=1 AND idCliente=? ORDER BY id DESC";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapPrestamo(rs));
            }
        }
        return lista;
    }

    public List<Prestamo> listarPorLibro(int idLibro) throws SQLException {
        String sql = "SELECT id, idCliente, idLibro, fecha, estado FROM Prestamo WHERE estado=1 AND idLibro=? ORDER BY id DESC";
        List<Prestamo> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapPrestamo(rs));
            }
        }
        return lista;
    }

    public boolean isLibroPrestado(int idLibro) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM Prestamo WHERE idLibro=? AND estado=1";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idLibro);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("total") > 0;
            }
        }
        return false;
    }

    private Prestamo mapPrestamo(ResultSet rs) throws SQLException {
        return new Prestamo(
                rs.getInt("id"),
                rs.getInt("idCliente"),
                rs.getInt("idLibro"),
                rs.getDate("fecha"),
                rs.getInt("estado")
        );
    }
}
