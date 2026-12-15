
package sgcc;

import java.math.BigDecimal;
import java.util.List;

public class ServicioRemoto {

    private final ConexionCliente conexion =
            new ConexionCliente();

    private String token;

    private Object solicitar(String operacion,
            Object... parametros) {

        try {

            Respuesta respuesta = conexion.enviar(
                    new Solicitud(operacion, parametros));

            if (!respuesta.isExitosa()) {
                throw new IllegalStateException(
                        respuesta.getMensaje());
            }

            return respuesta.getDatos();

        } catch (java.io.IOException |
                ClassNotFoundException ex) {

            throw new IllegalStateException(
                    "Error de comunicacion con el servidor: "
                    + ex.getMessage(), ex);
        }
    }

    // AUTENTICACION

    public AccesoSesion iniciarSesion(
            String usuario, String clave) {

        AccesoSesion acceso = (AccesoSesion)
                solicitar("LOGIN", usuario, clave);

        token = acceso.getToken();

        return acceso;
    }

    public void cerrarSesion() {

        if (token != null) {

            solicitar("LOGOUT", token);
            token = null;
        }
    }

    // CLIENTES

    public void agregarCliente(Cliente cliente) {

        solicitar("CLIENTE_AGREGAR",
                token,
                cliente.getIdentificacion(),
                cliente.getNombre(),
                cliente.getCorreo(),
                cliente.getTelefono());
    }

    public Cliente buscarCliente(String id) {

        return (Cliente) solicitar(
                "CLIENTE_BUSCAR", token, id);
    }

    public void actualizarCliente(Cliente cliente) {

        solicitar("CLIENTE_ACTUALIZAR",
                token,
                cliente.getIdentificacion(),
                cliente.getNombre(),
                cliente.getCorreo(),
                cliente.getTelefono());
    }

    public List<Cliente> listarClientes() {

        return convertirLista(
                solicitar("CLIENTE_LISTAR", token),
                Cliente.class);
    }

    // FACTURAS

    public void crearFactura(Factura factura) {

        String tipo = factura instanceof FacturaContado
                ? "Contado" : "Credito";

        solicitar("FACTURA_CREAR",
                token,
                factura.getNumero(),
                factura.getClienteId(),
                factura.getEmision().toString(),
                factura.getVencimiento().toString(),
                factura.getMontoOriginal().toPlainString(),
                tipo);
    }

    public Factura buscarFactura(String numero) {

        return (Factura) solicitar(
                "FACTURA_BUSCAR", token, numero);
    }

    public List<Factura> listarFacturas() {

        return convertirLista(
                solicitar("FACTURA_LISTAR", token),
                Factura.class);
    }

    public List<Factura> listarVencidas() {

        return convertirLista(
                solicitar("FACTURA_VENCIDAS", token),
                Factura.class);
    }

    // PAGOS

    public Pago aplicarPago(String factura,
            BigDecimal monto, String referencia) {

        return (Pago) solicitar(
                "PAGO_APLICAR",
                token,
                factura,
                monto.toPlainString(),
                referencia);
    }

    public List<Pago> listarPagos(String factura) {

        return convertirLista(
                solicitar("PAGO_LISTAR", token, factura),
                Pago.class);
    }

    // CONVERSION SEGURA DE LISTAS

    private <T> List<T> convertirLista(
            Object datos, Class<T> tipo) {

        if (!(datos instanceof List<?> lista)) {

            throw new IllegalStateException(
                    "Respuesta del servidor no valida");
        }

        return lista.stream()
                .map(tipo::cast)
                .toList();
    }
}
