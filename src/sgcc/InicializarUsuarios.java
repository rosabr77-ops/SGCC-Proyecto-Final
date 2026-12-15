
package sgcc;

public class InicializarUsuarios {

    public static void inicializar() throws Exception {

        UsuarioDAO dao = new UsuarioDAO();

        crearUsuario(dao, "admin", "admin123", "ADMIN");

        crearUsuario(dao, "gestor", "gestor123", "GESTOR");

        crearUsuario(dao, "supervisor", "supervisor123", "SUPERVISOR");
    }

    private static void crearUsuario(
            UsuarioDAO dao,
            String nombre,
            String clave,
            String rol) throws Exception {

        Usuario existente = dao.buscar(nombre);

        if (existente == null) {

            Usuario usuario = new Usuario(
                    nombre,
                    clave.toCharArray(),
                    rol
            );

            dao.agregar(usuario);

            System.out.println(
                    "Usuario " + nombre
                    + " creado correctamente. Rol: " + rol);

        } else {

            System.out.println(
                    "El usuario " + nombre + " ya existe.");
        }
    }

    public static void main(String[] args) {

        try {

            InicializarBD.inicializar();

            inicializar();

            System.out.println(
                    "Inicializacion de usuarios exitosa.");

        } catch (Exception ex) {

            System.err.println(
                    "Error: " + ex.getMessage());
        }
    }
}
