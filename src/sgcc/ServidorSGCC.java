
package sgcc;

import java.net.ServerSocket;
import java.net.Socket;
import java.net.InetAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorSGCC {

    public static final int PUERTO = 5051;

    public static void main(String[] args) {

        ExecutorService ejecutor =
                Executors.newFixedThreadPool(10);

        try {

            InicializarBD.inicializar();
            InicializarUsuarios.inicializar();

            try (ServerSocket servidor = new ServerSocket(
                    PUERTO, 50,
                    InetAddress.getByName("127.0.0.1"))) {

                System.out.println("==============================");
                System.out.println("SERVIDOR SGCC INICIADO");
                System.out.println("Puerto: " + PUERTO);
                System.out.println("Base de datos: SGCC_DB");
                System.out.println("Esperando conexiones...");
                System.out.println("==============================");

                while (true) {

                    Socket cliente = servidor.accept();

                    System.out.println(
                            "Cliente conectado: "
                            + cliente.getInetAddress());

                    ejecutor.execute((Runnable) new HiloServidor(cliente));
                }
            }

        } catch (Exception ex) {

            System.err.println(
                    "Error del servidor: "
                    + ex.getMessage());

        } finally {

            ejecutor.shutdown();
        }
    }
}

