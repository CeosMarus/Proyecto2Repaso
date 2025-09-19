package app.model;

public class Usuario {
    private Integer id;
    private String username;    // antes: usuario
    private String nombre;      // antes: nombreCompleto
    private String password;    // antes: contrasena
    private String rol;         // ADMIN o OPERADOR
    private int estado;         // 1 = activo, 0 = inactivo

    // Constructor vacío
    public Usuario() {}

    // Constructor para insertar
    public Usuario(String username, String nombre, String password, String rol, int estado) {
        this.username = username;
        this.nombre = nombre;
        this.password = password;
        this.rol = rol;
        this.estado = estado;
    }

    // Constructor completo
    public Usuario(Integer id, String username, String nombre, String password, String rol, int estado) {
        this.id = id;
        this.username = username;
        this.nombre = nombre;
        this.password = password;
        this.rol = rol;
        this.estado = estado;
    }

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public int getEstado() { return estado; }
    public void setEstado(int estado) { this.estado = estado; }


}
