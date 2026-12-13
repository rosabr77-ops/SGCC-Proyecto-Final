
package sgcc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;

public class UsuarioDAO {

    // Registrar usuario
    public void agregar(Usuario usuario) {

        String sql = """
            INSERT INTO USUARIOS
            (NOMBRE_USUARIO, ROL, SAL,
             HASH_CLAVE, ACTIVO)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, usuario.getNombreUsuario());
            ps.setString(2, usuario.getRol());
            ps.setString(3, usuario.getSal());
            ps.setString(4, usuario.getHashClave());
            ps.setBoolean(5, usuario.isActivo());

            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {

                throw new IllegalArgumentException(
                    "Usuario duplicado", e);
            }

            throw new IllegalStateException(
                "Error al registrar usuario: "
                + e.getMessage(), e);
        }
    }

    // Buscar usuario en la base de datos
    public Usuario buscar(String nombre) {

        String sql = """
            SELECT * FROM USUARIOS
            WHERE NOMBRE_USUARIO = ?
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, nombre);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new Usuario(
                        rs.getString("NOMBRE_USUARIO"),
                        rs.getString("ROL"),
                        rs.getString("SAL"),
                        rs.getString("HASH_CLAVE"),
                        rs.getBoolean("ACTIVO")
                    );
                }
            }

            return null;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al buscar usuario: "
                + e.getMessage(), e);
        }
    }

    // Validar credenciales
    public Usuario iniciarSesion(
            String nombre, char[] clave) {

        try {

            Usuario usuario = buscar(nombre);

            if (usuario != null
                    && usuario.autenticar(clave)) {

                return usuario;
            }

            return null;

        } finally {

            Arrays.fill(clave, '\0');
        }
    }

    // Activar o desactivar usuario
    public void actualizarEstado(
            String nombre, boolean activo) {

        String sql = """
            UPDATE USUARIOS
            SET ACTIVO = ?
            WHERE NOMBRE_USUARIO = ?
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setString(2, nombre);

            if (ps.executeUpdate() == 0) {

                throw new IllegalArgumentException(
                    "Usuario no encontrado");
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al actualizar usuario: "
                + e.getMessage(), e);
        }
    }
}
