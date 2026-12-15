
package sgcc;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.time.Instant;

public class GestorSesiones {

    private static final long DURACION_SEGUNDOS = 1800;

    private static final ConcurrentHashMap<String, Sesion>
            sesiones = new ConcurrentHashMap<>();

    private record Sesion(
            Usuario usuario,
            Instant vencimiento) {
    }

    public static String crearSesion(Usuario usuario) {

        sesiones.entrySet().removeIf(
                entrada -> !Instant.now().isBefore(
                        entrada.getValue().vencimiento()));

        String token = UUID.randomUUID().toString();

        Sesion sesion = new Sesion(
                usuario,
                Instant.now().plusSeconds(DURACION_SEGUNDOS)
        );

        sesiones.put(token, sesion);

        return token;
    }

    public static Usuario validarSesion(String token) {

        if (token == null || token.isBlank()) {
            return null;
        }

        Sesion sesion = sesiones.get(token);

        if (sesion == null) {
            return null;
        }

        if (!Instant.now().isBefore(sesion.vencimiento())) {

            sesiones.remove(token, sesion);

            return null;
        }

        return sesion.usuario();
    }

    public static void cerrarSesion(String token) {

        if (token != null) {
            sesiones.remove(token);
        }
    }
}
