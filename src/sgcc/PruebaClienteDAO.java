
package sgcc;

public class PruebaClienteDAO {

    public static void main(String[] args) {

        try {

            InicializarBD.inicializar();

            ClienteDAO dao = new ClienteDAO();

            Cliente cliente = new Cliente(
                "CLI001",
                "Cliente de prueba",
                "cliente@example.com",
                "88888888"
            );

            if (dao.buscar("CLI001") == null) {

                dao.agregar(cliente);

                System.out.println(
                    "Cliente registrado correctamente.");

            } else {

                System.out.println(
                    "El cliente de prueba ya existe.");
            }

            Cliente encontrado = dao.buscar("cli001");

            System.out.println(
                "Cliente encontrado: " + encontrado);

            encontrado.actualizarDatos(
                "Cliente de prueba actualizado",
                "cliente@example.com",
                "88888888"
            );

            dao.actualizar(encontrado);

            System.out.println(
                "Cliente actualizado correctamente.");

            System.out.println("\nListado de clientes:");

            for (Cliente c : dao.listar()) {

                System.out.println(
                    c.getIdentificacion() + " - "
                    + c.getNombre() + " - "
                    + c.getCorreo());
            }

            System.out.println(
                "\nPrueba ClienteDAO exitosa.");

        } catch (Exception e) {

            throw new IllegalStateException(
                "Error durante la prueba: "
                + e.getMessage(), e);
        }
    }
}
        