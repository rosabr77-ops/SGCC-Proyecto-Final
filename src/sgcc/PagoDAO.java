
package sgcc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class PagoDAO {

    // Aplicar pago mediante una transaccion
    public Pago aplicarPago(Factura factura,
                            BigDecimal monto,
                            String referencia) {

        if (factura == null) {
            throw new IllegalArgumentException(
                "Factura obligatoria");
        }

        if (monto == null || monto.signum() <= 0) {
            throw new PagoInvalidoException(
                "El monto debe ser positivo");
        }

        try {
            monto = monto.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new PagoInvalidoException(
                "El monto admite hasta dos decimales");
        }

        if (referencia == null || referencia.isBlank()) {
            throw new IllegalArgumentException(
                "Referencia obligatoria");
        }

        if (referencia.trim().length() > 100) {
            throw new IllegalArgumentException(
                "Referencia demasiado extensa");
        }

        String numero = factura.getNumero()
                .trim().toUpperCase(Locale.ROOT);

        String actualizar = """
            UPDATE FACTURAS
            SET PAGADO = PAGADO + ?
            WHERE NUMERO = ?
            AND MONTO_ORIGINAL - PAGADO >= ?
            """;

        String insertar = """
            INSERT INTO PAGOS
            (ID, FACTURA, FECHA, MONTO, REFERENCIA)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = ConexionBD.conectar()) {

            con.setAutoCommit(false);

            try {

                // Actualizar saldo de forma atomica
                try (PreparedStatement ps =
                        con.prepareStatement(actualizar)) {

                    ps.setBigDecimal(1, monto);
                    ps.setString(2, numero);
                    ps.setBigDecimal(3, monto);

                    int filas = ps.executeUpdate();

                    if (filas == 0) {
                        throw new PagoInvalidoException(
                            "Factura inexistente o saldo insuficiente");
                    }
                }

                Pago pago = new Pago(
                    UUID.randomUUID().toString(),
                    numero,
                    LocalDate.now(),
                    monto,
                    referencia.trim()
                );

                // Registrar el pago
                try (PreparedStatement ps =
                        con.prepareStatement(insertar)) {

                    ps.setString(1, pago.getId());
                    ps.setString(2, pago.getFactura());
                    ps.setDate(3,
                        Date.valueOf(pago.getFecha()));
                    ps.setBigDecimal(4, pago.getMonto());
                    ps.setString(5, pago.getReferencia());

                    ps.executeUpdate();
                }

                con.commit();

                return pago;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al registrar pago: "
                + e.getMessage(), e);
        }
    }

    // Consultar historial de pagos
    public List<Pago> listarPorFactura(String numero) {

        List<Pago> pagos = new ArrayList<>();

        String sql = """
            SELECT * FROM PAGOS
            WHERE FACTURA = ?
            ORDER BY FECHA, ID
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, numero.trim()
                    .toUpperCase(Locale.ROOT));

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Pago pago = new Pago(
                        rs.getString("ID"),
                        rs.getString("FACTURA"),
                        rs.getDate("FECHA").toLocalDate(),
                        rs.getBigDecimal("MONTO"),
                        rs.getString("REFERENCIA")
                    );

                    pagos.add(pago);
                }
            }

            return pagos;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al consultar pagos: "
                + e.getMessage(), e);
        }
    }
}
