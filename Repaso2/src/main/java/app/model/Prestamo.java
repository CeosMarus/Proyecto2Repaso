package app.model;

import java.util.Date;

public class Prestamo {
    private Integer id;
    private int idCliente;
    private int idLibro;
    private Date fecha;
    private int estado; // 1 = activo, 0 = devuelto

    public Prestamo() {}

    public Prestamo(Integer id, int idCliente, int idLibro, Date fecha, int estado) {
        this.id = id;
        this.idCliente = idCliente;
        this.idLibro = idLibro;
        this.fecha = fecha;
        this.estado = estado;
    }

    public Prestamo(int idCliente, int idLibro, Date fecha, int estado) {
        this(null, idCliente, idLibro, fecha, estado);
    }

    public Integer getId() { return id; }
    public int getIdCliente() { return idCliente; }
    public int getIdLibro() { return idLibro; }
    public Date getFecha() { return fecha; }
    public int getEstado() { return estado; }

    public void setId(Integer id) { this.id = id; }
    public void setIdCliente(int idCliente) { this.idCliente = idCliente; }
    public void setIdLibro(int idLibro) { this.idLibro = idLibro; }
    public void setFecha(Date fecha) { this.fecha = fecha; }
    public void setEstado(int estado) { this.estado = estado; }
}
