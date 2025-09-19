// src/main/java/app/model/Cliente.java
package app.model;

public class Cliente {
    private Integer id;
    private String nombre;
    private String nit;
    private String telefono;
    private int estado; // 1 = Activo, 0 = Inactivo

    public Cliente() {}

    public Cliente(Integer id, String nombre, String nit, String telefono, int estado) {
        this.id = id;
        this.nombre = nombre;
        this.nit = nit;
        this.telefono = telefono;
        this.estado = estado;
    }

    public Cliente(String nombre, String nit, String telefono, int estado) {
        this(null, nombre, nit, telefono, estado);
    }

    public Integer getId() { return id; }
    public String getNombre() { return nombre; }
    public String getNit() { return nit; }
    public String getTelefono() { return telefono; }
    public int getEstado() { return estado; }

    public void setId(Integer id) { this.id = id; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setNit(String nit) { this.nit = nit; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public void setEstado(int estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Cliente{id=" + id + ", nombre='" + nombre + "'}";
    }
}
