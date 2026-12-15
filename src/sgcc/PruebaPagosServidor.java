
package sgcc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import javax.swing.JOptionPane;

public class PruebaPagosServidor {

    public static void main(String[] args) throws Exception {

        ConexionCliente conexion = new ConexionCliente();

        String clave = JOptionPane.showInputDialog(
                "Ingrese la clave del usuario admin");

        if (clave == null) {
            return;
        }

        Respuesta login = verificar(conexion.enviar(
                new Solicitud("LOGIN", "admin", clave)));

        AccesoSesion acceso = (AccesoSesion) login.getDatos();
        String token = acceso.getToken();

        try {

            String id = UUID.randomUUID().toString()
                    .substring(0, 8);

            String cliente = "CLI-P-" + id;
            String factura = "FAC-P-" + id;

            verificar(conexion.enviar(
                    new Solicitud("CLIENTE_AGREGAR",
                            token, cliente,
                            "Cliente prueba pagos",
                            "prueba@example.com",
                            "88888888")));

            verificar(conexion.enviar(
                    new Solicitud("FACTURA_CREAR",
                            token, factura, cliente,
                            LocalDate.now().minusDays(60).toString(),
                            LocalDate.now().minusDays(30).toString(),
                            "350000.00", "Credito")));

            verificar(conexion.enviar(
                    new Solicitud("PAGO_APLICAR",
                            token, factura,
                            "100000.00", "TRANSFERENCIA-001")));

            Respuesta consulta = verificar(conexion.enviar(
                    new Solicitud("FACTURA_BUSCAR",
                            token, factura)));

            Factura actualizada =
                    (Factura) consulta.getDatos();

            BigDecimal saldo = actualizada.calcularSaldo();

            System.out.println("Saldo original: 350000.00");
            System.out.println("Pago aplicado: 100000.00");
            System.out.println("Saldo pendiente: " + saldo);

            if (saldo.compareTo(
                    new BigDecimal("250000.00")) != 0) {

                throw new IllegalStateException(
                        "El saldo actualizado es incorrecto");
            }

            Respuesta exceso = conexion.enviar(
                    new Solicitud("PAGO_APLICAR",
                            token, factura,
                            "300000.00", "PAGO-INVALIDO"));

            if (exceso.isExitosa()) {
                throw new IllegalStateException(
                        "Se acepto un pago superior al saldo");
            }

            System.out.println(
                    "Pago excesivo rechazado correctamente");

            Respuesta historial = verificar(conexion.enviar(
                    new Solicitud("PAGO_LISTAR",
                            token, factura)));

            List<?> pagos = (List<?>) historial.getDatos();

            System.out.println(
                    "Total de pagos registrados: " + pagos.size());

            if (pagos.size() != 1) {
                throw new IllegalStateException(
                        "Historial de pagos incorrecto");
            }

            System.out.println(
                    "PRUEBAS DE PAGOS EXITOSAS");

        } finally {

            verificar(conexion.enviar(
                    new Solicitud("LOGOUT", token)));
        }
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
