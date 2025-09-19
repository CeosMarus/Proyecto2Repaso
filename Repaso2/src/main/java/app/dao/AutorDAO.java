package app.dao;

import app.db.Conexion;
import app.model.Autor;

import java.sql.*;
        import java.util.ArrayList;
import java.util.List;

public class AutorDAO {

    /** Insertar Autor */
    public int insertar(Autor a) throws SQLException {
        String sql = "INSERT INTO Autor(nombre, biografia, estado) VALUES(?,?,?)";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getBiografia());
            ps.setInt(3, a.getEstado());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Actualizar Autor */
    public boolean actualizar(Autor a) throws SQLException {
        String sql = "UPDATE Autor SET nombre=?, biografia=?, estado=? WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a.getNombre());
            ps.setString(2, a.getBiografia());
            ps.setInt(3, a.getEstado());
            ps.setInt(4, a.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /** Eliminación lógica */
    public boolean eliminar(int id) throws SQLException {
        String sql = "UPDATE Autor SET estado=0 WHERE id=?";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Listar autores activos */
    public List<Autor> listar() throws SQLException {
        String sql = "SELECT * FROM Autor WHERE estado=1 ORDER BY nombre";
        List<Autor> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Autor(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("biografia"),
                        rs.getInt("estado")
                ));
            }
        }
        return lista;
    }

    /** Búsqueda por nombre (tiempo real) */
    public List<Autor> buscarPorNombre(String nombre) throws SQLException {
        String sql = "SELECT * FROM Autor WHERE estado=1 AND nombre LIKE ? ORDER BY nombre";
        List<Autor> lista = new ArrayList<>();
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Autor(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getString("biografia"),
                            rs.getInt("estado")
                    ));
                }
            }
        }
        return lista;
    }
}
