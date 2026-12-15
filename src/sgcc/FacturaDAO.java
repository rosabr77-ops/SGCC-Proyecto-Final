
package sgcc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FacturaDAO {

    // Registrar una factura
    public void crear(Factura factura) {

        String sql = """
            INSERT INTO FACTURAS
            (NUMERO, CLIENTE_ID, EMISION, VENCIMIENTO,
             MONTO_ORIGINAL, PAGADO, TIPO)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, normalizar(factura.getNumero()));
            ps.setString(2, normalizar(factura.getClienteId()));
            ps.setDate(3, Date.valueOf(factura.getEmision()));
            ps.setDate(4, Date.valueOf(factura.getVencimiento()));
            ps.setBigDecimal(5, factura.getMontoOriginal());
            ps.setBigDecimal(6, BigDecimal.ZERO);
            ps.setString(7, factura.getTipo());

            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                    "Número de factura duplicado", e);
            }

            if ("23503".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                    "El cliente indicado no existe", e);
            }

            throw new IllegalStateException(
                "Error al registrar factura: "
                + e.getMessage(), e);
        }
    }

    // Buscar factura por número
    public Factura buscar(String numero) {

        String sql = """
            SELECT * FROM FACTURAS
            WHERE NUMERO = ?
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, normalizar(numero));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirFactura(rs);
                }
            }

            return null;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al buscar factura: "
                + e.getMessage(), e);
        }
    }

    // Listar todas las facturas
    public List<Factura> listar() {

        String sql = """
            SELECT * FROM FACTURAS
            ORDER BY VENCIMIENTO, NUMERO
            """;

        return consultarFacturas(sql);
    }

    // Listar facturas vencidas
    public List<Factura> listarVencidas() {

        String sql = """
            SELECT * FROM FACTURAS
            WHERE VENCIMIENTO < CURRENT_DATE
            AND MONTO_ORIGINAL > PAGADO
            ORDER BY VENCIMIENTO
            """;

        return consultarFacturas(sql);
    }

    // Ejecutar consultas de facturas
    private List<Factura> consultarFacturas(String sql) {

        List<Factura> facturas = new ArrayList<>();

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                facturas.add(convertirFactura(rs));
            }

            return facturas;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al consultar facturas: "
                + e.getMessage(), e);
        }
    }

    // Convertir registro SQL en objeto Factura
    private Factura convertirFactura(ResultSet rs)
            throws SQLException {

        String numero = rs.getString("NUMERO");
        String clienteId = rs.getString("CLIENTE_ID");

        LocalDate emision =
                rs.getDate("EMISION").toLocalDate();

        LocalDate vencimiento =
                rs.getDate("VENCIMIENTO").toLocalDate();

        BigDecimal monto =
                rs.getBigDecimal("MONTO_ORIGINAL");

        BigDecimal pagado =
                rs.getBigDecimal("PAGADO");

        String tipo = rs.getString("TIPO");

        Factura factura;

        if ("Contado".equalsIgnoreCase(tipo)) {

            factura = new FacturaContado(
                numero, clienteId, emision, monto);

        } else if ("Crédito".equalsIgnoreCase(tipo)) {

            factura = new FacturaCredito(
                numero, clienteId, emision,
                vencimiento, monto);

        } else {

            factura = new Factura(
                numero, clienteId, emision,
                vencimiento, monto);
        }

        if (pagado.signum() > 0) {
            factura.aplicar(pagado);
        }

        return factura;
    }

    private String normalizar(String valor) {

        return valor.trim().toUpperCase(Locale.ROOT);
    }
}
