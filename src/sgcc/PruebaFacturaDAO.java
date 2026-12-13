
package sgcc;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PruebaFacturaDAO {

    public static void main(String[] args) {

        try {

            InicializarBD.inicializar();

            ClienteDAO clienteDAO = new ClienteDAO();
            FacturaDAO facturaDAO = new FacturaDAO();

            // Verificar que exista el cliente
            if (clienteDAO.buscar("CLI001") == null) {

                clienteDAO.agregar(new Cliente(
                    "CLI001",
                    "Cliente de prueba",
                    "cliente@example.com",
                    "88888888"
                ));
            }

            // Crear factura de contado
            Factura contado = new FacturaContado(
                "FAC001",
                "CLI001",
                LocalDate.now(),
                new BigDecimal("150000.00")
            );

            // Crear factura de crédito vencida
            Factura credito = new FacturaCredito(
                "FAC002",
                "CLI001",
                LocalDate.now().minusDays(60),
                LocalDate.now().minusDays(30),
                new BigDecimal("350000.00")
            );

            if (facturaDAO.buscar("FAC001") == null) {
                facturaDAO.crear(contado);
                System.out.println(
                    "Factura de contado registrada.");
            }

            if (facturaDAO.buscar("FAC002") == null) {
                facturaDAO.crear(credito);
                System.out.println(
                    "Factura de crédito registrada.");
            }

            // Consultar todas las facturas
            System.out.println("\nLISTADO DE FACTURAS");

            for (Factura f : facturaDAO.listar()) {

                System.out.println(
                    "Número: " + f.getNumero()
                    + " | Tipo: " + f.getTipo()
                    + " | Saldo: " + f.calcularSaldo()
                    + " | Estado: " + f.getEstado()
                );
            }

            // Consultar facturas vencidas
            System.out.println("\nFACTURAS VENCIDAS");

            for (Factura f : facturaDAO.listarVencidas()) {

                System.out.println(
                    f.getNumero()
                    + " | Saldo: " + f.calcularSaldo()
                    + " | Días de mora: "
                    + f.calcularDiasMora()
                );
            }

            System.out.println(
                "\nPrueba FacturaDAO exitosa.");

        } catch (Exception e) {

            throw new IllegalStateException(
                "Error durante la prueba: "
                + e.getMessage(), e);
        }
    }
}
