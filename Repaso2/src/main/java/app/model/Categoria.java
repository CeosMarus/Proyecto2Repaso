package app.model;

import app.db.Conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Categoria {
    private Integer id;      // null al insertar
    private String nombre;
    private int estado;      // 1 = Activo, 0 = Inactivo

    public Categoria() {}

    public Categoria(Integer id, String nombre, int estado) {
        this.id = id;
        this.nombre = nombre;
        this.estado = estado;
    }

    public Categoria(String nombre, int estado) {
        this(null, nombre, estado);
    }

    // Método para buscar categorías por nombre (en CategoriaDAO)
    public List<Categoria> buscarPorNombre(String nombre) throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, estado FROM Categoria WHERE nombre LIKE ? ORDER BY id DESC";
        try (Connection con = Conexion.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Categoria(
                            rs.getInt("id"),
                            rs.getString("nombre"),
                            rs.getInt("estado")
                    ));
                }
            }
        }
        return lista;
    }


    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public int getEstado() { return estado; }

    public void setId(Integer id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setEstado(int estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Categoria{id=" + id + ", nombre='" + nombre + "'}";
    }
}
