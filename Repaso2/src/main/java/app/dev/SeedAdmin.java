import app.dao.UsuarioDAO;
import app.model.Usuario;
import org.mindrot.jbcrypt.BCrypt;

public class SeedAdmin{
    public static void main(String[] args) {
        try {
            UsuarioDAO dao = new UsuarioDAO();

            Usuario admin = new Usuario();
            admin.setUsername("admin");
            // Hash con BCrypt
            String hashed = BCrypt.hashpw("admin123", BCrypt.gensalt());
            admin.setPassword(hashed);
            admin.setNombre("Administrador");
            admin.setRol("ADMIN");

            int id = dao.insertar(admin);
            System.out.println("Admin creado con id=" + id);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
