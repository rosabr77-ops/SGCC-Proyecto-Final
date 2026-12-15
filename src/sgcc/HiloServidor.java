
package sgcc;

import java.net.Socket;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputFilter;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.time.LocalDate;

public class HiloServidor implements Runnable {

    private final Socket cliente;

    public HiloServidor(Socket cliente) {
        this.cliente = cliente;
    }

    @Override
    public void run() {

        try (Socket socket = cliente) {

            socket.setSoTimeout(30000);

            try (ObjectOutputStream salida =
                    new ObjectOutputStream(
                            socket.getOutputStream())) {

                salida.flush();

                try (ObjectInputStream entrada =
                        new ObjectInputStream(
                                socket.getInputStream())) {

                    entrada.setObjectInputFilter(
                        ObjectInputFilter.Config.createFilter(
                            "maxdepth=10;maxrefs=100;"
                            + "maxbytes=65536;maxarray=100;"
                            + "sgcc.Solicitud;"
                            + "java.lang.String;"
                            + "java.lang.Object;!*"
                        )
                    );

                    Object objeto = entrada.readObject();

                    Respuesta respuesta =
                        objeto instanceof Solicitud solicitud
                        ? procesar(solicitud)
                        : new Respuesta(false,
                                "Solicitud no valida", null);

                    salida.writeObject(respuesta);
                    salida.flush();
                }
            }

        } catch (Exception ex) {

            System.err.println(
                    "Error de conexion: " + ex.getMessage());

        } finally {

            System.out.println(
                    "Conexion del cliente finalizada");
        }
    }

    private Respuesta procesar(Solicitud solicitud) {

        try {

            String operacion = solicitud.getOperacion();
            Object[] p = solicitud.getParametros();

            if ("PING".equals(operacion)) {

                return new Respuesta(true,
                        "Servidor SGCC disponible", null);
            }

            if ("LOGIN".equals(operacion)) {

                validarParametros(p, 2);

                Usuario usuario = new UsuarioDAO()
                        .iniciarSesion(
                            (String) p[0],
                            ((String) p[1]).toCharArray());

                if (usuario == null) {

                    return new Respuesta(false,
                            "Credenciales invalidas", null);
                }

                String token =
                        GestorSesiones.crearSesion(usuario);

                AccesoSesion acceso = new AccesoSesion(
                        usuario.getNombreUsuario(),
                        usuario.getRol(),
                        token);

                return new Respuesta(true,
                        "Acceso autorizado", acceso);
            }

            if (p.length == 0
                    || !(p[0] instanceof String token)) {

                return new Respuesta(false,
                        "Sesion requerida", null);
            }

            Usuario sesion =
                    GestorSesiones.validarSesion(token);

            if (sesion == null) {

                return new Respuesta(false,
                        "Sesion invalida o vencida", null);
            }

            if ("LOGOUT".equals(operacion)) {

                validarParametros(p, 1);
                GestorSesiones.cerrarSesion(token);

                return new Respuesta(true,
                        "Sesion finalizada", null);
            }

            Usuario usuario = new UsuarioDAO()
                    .buscar(sesion.getNombreUsuario());

            if (usuario == null || !usuario.isActivo()) {

                GestorSesiones.cerrarSesion(token);

                return new Respuesta(false,
                        "Usuario inactivo", null);
            }

            boolean puedeConsultar =
                    "ADMIN".equals(usuario.getRol())
                    || "SUPERVISOR".equals(usuario.getRol())
                    || "GESTOR".equals(usuario.getRol());

            boolean puedeGestionar =
                    "ADMIN".equals(usuario.getRol())
                    || "GESTOR".equals(usuario.getRol());

            if (!puedeConsultar) {

                return new Respuesta(false,
                        "Acceso no autorizado", null);
            }

            ClienteDAO dao = new ClienteDAO();

            switch (operacion) {

                case "CLIENTE_AGREGAR":

                    if (!puedeGestionar) {
                        return sinPermiso();
                    }

                    validarParametros(p, 5);

                    Cliente nuevo = new Cliente(
                            (String) p[1],
                            (String) p[2],
                            (String) p[3],
                            (String) p[4]);

                    dao.agregar(nuevo);

                    return new Respuesta(true,
                            "Cliente registrado", null);

                case "CLIENTE_BUSCAR":

                    validarParametros(p, 2);

                    Cliente encontrado =
                            dao.buscar((String) p[1]);

                    return new Respuesta(true,
                            encontrado == null
                            ? "Cliente no encontrado"
                            : "Cliente encontrado",
                            encontrado);

                case "CLIENTE_LISTAR":

                    validarParametros(p, 1);

                    return new Respuesta(true,
                            "Clientes consultados",
                            new ArrayList<>(dao.listar()));

                case "CLIENTE_ACTUALIZAR":

                    if (!puedeGestionar) {
                        return sinPermiso();
                    }

                    validarParametros(p, 5);

                    Cliente actualizar =
                            dao.buscar((String) p[1]);

                    if (actualizar == null) {

                        return new Respuesta(false,
                                "Cliente no encontrado", null);
                    }

                    actualizar.actualizarDatos(
                            (String) p[2],
                            (String) p[3],
                            (String) p[4]);

                    dao.actualizar(actualizar);

                    return new Respuesta(true,
                            "Cliente actualizado", null);

                case "FACTURA_CREAR":

                    if (!puedeGestionar) {
                        return sinPermiso();
                    }

                    validarParametros(p, 7);

                    LocalDate emision =
                            LocalDate.parse((String) p[3]);

                    LocalDate vencimiento =
                            LocalDate.parse((String) p[4]);

                    BigDecimal monto =
                            new BigDecimal((String) p[5]);

                    String tipo = (String) p[6];

                    Factura nuevaFactura;

                    if ("Contado".equals(tipo)) {

                        nuevaFactura = new FacturaContado(
                                (String) p[1],
                                (String) p[2],
                                emision,
                                monto);

                    } else if ("Credito".equals(tipo)) {

                        nuevaFactura = new FacturaCredito(
                                (String) p[1],
                                (String) p[2],
                                emision,
                                vencimiento,
                                monto);

                    } else {

                        throw new IllegalArgumentException(
                                "Tipo de factura invalido");
                    }

                    new FacturaDAO().crear(nuevaFactura);

                    return new Respuesta(true,
                            "Factura registrada", null);

                case "FACTURA_BUSCAR":

                    validarParametros(p, 2);

                    Factura facturaEncontrada =
                            new FacturaDAO().buscar(
                                    (String) p[1]);

                    return new Respuesta(true,
                            facturaEncontrada == null
                            ? "Factura no encontrada"
                            : "Factura encontrada",
                            facturaEncontrada);

                case "FACTURA_LISTAR":

                    validarParametros(p, 1);

                    return new Respuesta(true,
                            "Facturas consultadas",
                            new ArrayList<>(
                                new FacturaDAO().listar()));

                case "FACTURA_VENCIDAS":

                    validarParametros(p, 1);

                    return new Respuesta(true,
                            "Facturas vencidas consultadas",
                            new ArrayList<>(
                                new FacturaDAO().listarVencidas()));

                case "PAGO_APLICAR": {
                    if (!puedeGestionar) {
                        return sinPermiso();
                    }
                    validarParametros(p, 4);
                    Factura facturaPago = new FacturaDAO().buscar((String) p[1]);
                    if (facturaPago == null) {
                        return new Respuesta(false, "Factura no encontrada", null);
                    }
                    BigDecimal montoPago = new BigDecimal((String) p[2]);
                    try {
                        Pago pago = new PagoDAO().aplicarPago(
                                facturaPago, montoPago, (String) p[3]);
                        return new Respuesta(true, "Pago aplicado", pago);
                    } catch (PagoInvalidoException ex) {
                        return new Respuesta(false, ex.getMessage(), null);
                    } catch (ArithmeticException ex) {
                        return new Respuesta(false, "Monto con decimales invalidos", null);
                    }
                }

                case "PAGO_LISTAR": {
                    validarParametros(p, 2);
                    return new Respuesta(true, "Pagos consultados",
                            new ArrayList<>(new PagoDAO().listarPorFactura((String) p[1])));
                }

                default:

                    return new Respuesta(false,
                            "Operacion no reconocida", null);
            }

        } catch (IllegalArgumentException ex) {

            return new Respuesta(false,
                    ex.getMessage(), null);

        } catch (Exception ex) {

            System.err.println(
                    "Error interno: " + ex.getMessage());

            return new Respuesta(false,
                    "Error interno del servidor", null);
        }
    }

    private void validarParametros(Object[] p, int cantidad) {

        if (p.length != cantidad) {

            throw new IllegalArgumentException(
                    "Cantidad de parametros incorrecta");
        }

        for (Object valor : p) {

            if (!(valor instanceof String texto)
                    || texto.length() > 1024) {

                throw new IllegalArgumentException(
                        "Parametro invalido");
            }
        }
    }

    private Respuesta sinPermiso() {

        return new Respuesta(false,
                "Permisos insuficientes", null);
    }
}

