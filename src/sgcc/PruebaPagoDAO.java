
package sgcc;

import java.math.BigDecimal;

public class PruebaPagoDAO {

    public static void main(String[] args) {

        FacturaDAO facturaDAO = new FacturaDAO();
        PagoDAO pagoDAO = new PagoDAO();

        Factura factura = facturaDAO.buscar("FAC002");

        if (factura == null) {
            throw new IllegalStateException(
                "Factura de prueba no encontrada");
        }

        System.out.println(
            "Factura: " + factura.getNumero());

        System.out.println(
            "Saldo inicial: " + factura.calcularSaldo());

        BigDecimal monto = new BigDecimal("100000.00");
        String referencia = "TRANSFERENCIA-001";

        boolean existe = pagoDAO
                .listarPorFactura("FAC002")
                .stream()
                .anyMatch(p -> referencia.equals(
                        p.getReferencia()));

        if (!existe) {

            Pago pago = pagoDAO.aplicarPago(
                factura, monto, referencia);

            System.out.println(
                "Pago registrado correctamente.");

            System.out.println(
                "Monto aplicado: " + pago.getMonto());

        } else {

            System.out.println(
                "El pago de prueba ya existe.");
        }

        // Recuperar saldo actualizado desde Derby
        factura = facturaDAO.buscar("FAC002");

        System.out.println(
            "Saldo actualizado: "
            + factura.calcularSaldo());

        System.out.println(
            "Estado: " + factura.getEstado());

        // Validar rechazo de pago superior al saldo
        System.out.println("\nPRUEBA DE CONTROL");

        try {

            pagoDAO.aplicarPago(
                factura,
                factura.calcularSaldo().add(BigDecimal.ONE),
                "PAGO-INVALIDO"
            );

            throw new IllegalStateException(
                "ERROR: se acepto un pago invalido");

        } catch (PagoInvalidoException e) {

            System.out.println(
                "Pago rechazado correctamente.");

            System.out.println(
                "Motivo: " + e.getMessage());
        }

        System.out.println("\nHISTORIAL DE PAGOS");

        for (Pago p : pagoDAO.listarPorFactura("FAC002")) {

            System.out.println(
                "Referencia: " + p.getReferencia()
                + " | Monto: " + p.getMonto()
                + " | Fecha: " + p.getFecha()
            );
        }

        System.out.println(
            "\nPrueba PagoDAO exitosa.");
    }
}
