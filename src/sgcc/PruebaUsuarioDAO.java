
package sgcc;

public class PruebaUsuarioDAO {

    public static void main(String[] args) {

        UsuarioDAO dao = new UsuarioDAO();

        String nombre = "admin_prueba";

        // Crear usuario ficticio para pruebas
        if (dao.buscar(nombre) == null) {

            Usuario admin = new Usuario(
                nombre,
                "admin123".toCharArray(),
                "ADMIN"
            );

            dao.agregar(admin);

            System.out.println(
                "Usuario de prueba registrado.");
        }

        dao.actualizarEstado(nombre, true);

        System.out.println("\nPRUEBA 1: ACCESO CORRECTO");

        Usuario usuario = dao.iniciarSesion(
            nombre,
            "admin123".toCharArray()
        );

        if (usuario == null) {

            throw new IllegalStateException(
                "Error: acceso valido rechazado");
        }

        System.out.println("Acceso autorizado.");

        System.out.println(
            "Usuario: " + usuario.getNombreUsuario());

        System.out.println(
            "Rol: " + usuario.getRol());

        System.out.println(
            "\nPRUEBA 2: CONTRASENA INCORRECTA");

        if (dao.iniciarSesion(
                nombre,
                "incorrecta".toCharArray()) != null) {

            throw new IllegalStateException(
                "Error: acceso invalido autorizado");
        }

        System.out.println("Acceso denegado correctamente.");

        System.out.println(
            "\nPRUEBA 3: USUARIO INEXISTENTE");

        if (dao.iniciarSesion(
                "usuario_inexistente",
                "admin123".toCharArray()) != null) {

            throw new IllegalStateException(
                "Error: usuario inexistente autorizado");
        }

        System.out.println("Acceso denegado correctamente.");

        System.out.println(
            "\nPRUEBA 4: USUARIO DESACTIVADO");

        dao.actualizarEstado(nombre, false);

        try {

            if (dao.iniciarSesion(
                    nombre,
                    "admin123".toCharArray()) != null) {

                throw new IllegalStateException(
                    "Error: usuario inactivo autorizado");
            }

            System.out.println(
                "Acceso denegado correctamente.");

        } finally {

            // Mantener desactivada la cuenta de prueba
            dao.actualizarEstado(nombre, false);
        }

        System.out.println(
            "\nPrueba UsuarioDAO exitosa.");
    }
}
