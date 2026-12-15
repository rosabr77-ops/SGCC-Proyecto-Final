
package sgcc;

import java.net.Socket;
import java.net.InetSocketAddress;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputFilter;
import java.io.IOException;

public class ConexionCliente {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 5051;

    public Respuesta enviar(Solicitud solicitud)
            throws IOException, ClassNotFoundException {

        try (Socket socket = new Socket()) {

            socket.connect(
                    new InetSocketAddress(HOST, PUERTO),
                    5000);

            socket.setSoTimeout(30000);

            try (ObjectOutputStream salida =
                    new ObjectOutputStream(
                            socket.getOutputStream())) {

                salida.flush();

                try (ObjectInputStream entrada =
                        new ObjectInputStream(
                                socket.getInputStream())) {

                    ObjectInputFilter filtro =
                        ObjectInputFilter.Config.createFilter(
                            "maxdepth=20;maxrefs=100000;"
                            + "maxbytes=8388608;maxarray=100000;"
                            + "sgcc.Respuesta;"
                            + "sgcc.AccesoSesion;"
                            + "sgcc.Cliente;"
                            + "sgcc.Factura;"
                            + "sgcc.FacturaContado;"
                            + "sgcc.FacturaCredito;"
                            + "sgcc.Pago;"
                            + "java.math.BigDecimal;"
                            + "java.math.BigInteger;"
                            + "java.lang.Number;"
                            + "java.time.LocalDate;"
                            + "java.time.Ser;"
                            + "java.util.ArrayList;"
                            + "java.lang.Object;"
                            + "java.lang.String;!*"
                        );

                    entrada.setObjectInputFilter(info -> {

                        ObjectInputFilter.Status estado =
                                filtro.checkInput(info);

                        if (estado ==
                                ObjectInputFilter.Status.REJECTED) {

                            System.err.println(
                                "FILTRO: CLASE RECHAZADA: "
                                + (info.serialClass() == null
                                    ? "Limite de seguridad"
                                    : info.serialClass().getName()));
                        }

                        return estado;
                    });

                    salida.writeObject(solicitud);
                    salida.flush();

                    Object objeto = entrada.readObject();

                    if (objeto instanceof Respuesta respuesta) {
                        return respuesta;
                    }

                    throw new IOException(
                            "Respuesta del servidor no valida");
                }
            }
        }
    }
}
