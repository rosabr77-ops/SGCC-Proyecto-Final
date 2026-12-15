
package sgcc;

public class PruebaAutenticacion {

    public static void main(String[] args) {

        ConexionCliente cliente = new ConexionCliente();

        System.out.println("==============================");
        System.out.println("PRUEBAS DE AUTENTICACION SGCC");
        System.out.println("==============================");

        int exitosas = 0;

        if (probar(cliente,
                "Acceso valido",
                "admin",
                "admin123",
                true)) {
            exitosas++;
        }

        if (probar(cliente,
                "Contrasena incorrecta",
                "admin",
                "incorrecta",
                false)) {
            exitosas++;
        }

        if (probar(cliente,
                "Usuario inexistente",
                "usuario_inexistente",
                "admin123",
                false)) {
            exitosas++;
        }

        System.out.println("==============================");
        System.out.println("Pruebas superadas: "
                + exitosas + " de 3");

        if (exitosas == 3) {
            System.out.println("AUTENTICACION EXITOSA");
        } else {
            System.out.println("REVISAR RESULTADOS");
        }

        System.out.println("==============================");
    }

    private static boolean probar(
            ConexionCliente cliente,
            String prueba,
            String usuario,
            String clave,
            boolean esperado) {

        System.out.println("\nPrueba: " + prueba);

        try {

            Solicitud solicitud = new Solicitud(
                    "LOGIN", usuario, clave);

            Respuesta respuesta =
                    cliente.enviar(solicitud);

            System.out.println(
                    "Usuario: " + usuario);

            System.out.println(
                    "Mensaje: " + respuesta.getMensaje());

            if (respuesta.isExitosa()) {

                System.out.println(
                        "Rol: " + respuesta.getDatos());
            }

            boolean correcta =
                    respuesta.isExitosa() == esperado
                    && (esperado
                        ? "ADMIN".equals(respuesta.getDatos())
                        : "Credenciales invalidas".equals(
                            respuesta.getMensaje()));

            System.out.println("Resultado: "
                    + (correcta ? "CORRECTO" : "FALLIDO"));

            return correcta;

        } catch (Exception ex) {

            System.err.println(
                    "Error: " + ex.getMessage());

            return false;
        }
    }
}
