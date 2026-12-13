
package sgcc;

import java.net.Socket;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputFilter;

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

                    Respuesta respuesta;

                    if (objeto instanceof Solicitud solicitud) {

                        respuesta = procesar(solicitud);

                    } else {

                        respuesta = new Respuesta(
                                false,
                                "Solicitud no valida",
                                null);
                    }

                    salida.writeObject(respuesta);
                    salida.flush();
                }
            }

        } catch (Exception ex) {

            System.err.println(
                    "Error de conexion: "
                    + ex.getMessage());

        } finally {

            System.out.println(
                    "Conexion del cliente finalizada");
        }
    }

    private Respuesta procesar(Solicitud solicitud) {

        if ("PING".equals(solicitud.getOperacion())) {

            return new Respuesta(
                    true,
                    "Servidor SGCC disponible",
                    null);
        }

        return new Respuesta(
                false,
                "Operacion no reconocida",
                null);
    }
}

