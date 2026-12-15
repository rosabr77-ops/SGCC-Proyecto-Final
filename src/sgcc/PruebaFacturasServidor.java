
package sgcc;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class PruebaFacturasServidor {

    public static void main(String[] args) throws Exception {

        ConexionCliente conexion = new ConexionCliente();

        Respuesta login = verificar(conexion.enviar(
                new Solicitud("LOGIN", "admin", "admin123")));

        AccesoSesion acceso =
                (AccesoSesion) login.getDatos();

        String token = acceso.getToken();

        String codigo = UUID.randomUUID()
                .toString().substring(0, 8);

        String cliente = "CLI-" + codigo;
        String factura = "FAC-" + codigo;

        try {

            verificar(conexion.enviar(
                new Solicitud("CLIENTE_AGREGAR",
                    token, cliente,
                    "Cliente prueba facturas",
                    "prueba@ejemplo.com",
                    "88888888")));

            verificar(conexion.enviar(
                new Solicitud("FACTURA_CREAR",
                    token, factura, cliente,
                    LocalDate.now().minusDays(60).toString(),
                    LocalDate.now().minusDays(30).toString(),
                    "350000.00", "Credito")));

            Respuesta consulta = verificar(conexion.enviar(
                new Solicitud("FACTURA_BUSCAR",
                    token, factura)));

            Factura f = (Factura) consulta.getDatos();

            if (f == null
                    || f.calcularSaldo().compareTo(
                        new BigDecimal("350000.00")) != 0) {

                throw new IllegalStateException(
                        "Factura o saldo incorrecto");
            }

            System.out.println("Factura: " + f.getNumero());
            System.out.println("Saldo: " + f.calcularSaldo());
            System.out.println("Dias mora: "
                    + f.calcularDiasMora());

            List<?> facturas = (List<?>) verificar(
                conexion.enviar(
                    new Solicitud("FACTURA_LISTAR",
                        token))).getDatos();

            System.out.println("Total facturas: "
                    + facturas.size());

            List<?> vencidas = (List<?>) verificar(
                conexion.enviar(
                    new Solicitud("FACTURA_VENCIDAS",
                        token))).getDatos();

            boolean encontrada = vencidas.stream()
                    .anyMatch(item -> item instanceof Factura fac
                        && factura.equalsIgnoreCase(
                            fac.getNumero()));

            if (!encontrada) {

                throw new IllegalStateException(
                        "No se encontro la factura vencida");
            }

            System.out.println("Total vencidas: "
                    + vencidas.size());

        } finally {

            verificar(conexion.enviar(
                    new Solicitud("LOGOUT", token)));
        }

        System.out.println(
                "PRUEBAS DE FACTURAS EXITOSAS");
    }

    private static Respuesta verificar(Respuesta respuesta) {

        if (!respuesta.isExitosa()) {

            throw new IllegalStateException(
                    respuesta.getMensaje());
        }

        System.out.println(respuesta.getMensaje());

        return respuesta;
    }
}
