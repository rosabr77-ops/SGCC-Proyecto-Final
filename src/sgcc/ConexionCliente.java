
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
                5000
            );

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
                            + "sgcc.Respuesta;"
                            + "java.lang.String;!*"
                        )
                    );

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
