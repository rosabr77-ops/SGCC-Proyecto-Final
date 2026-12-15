
package sgcc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ClienteDAO {

    // Registrar un nuevo cliente
    public void agregar(Cliente cliente) {

        String sql = """
            INSERT INTO CLIENTES
            (IDENTIFICACION, NOMBRE, CORREO, TELEFONO, ACTIVO)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, normalizar(cliente.getIdentificacion()));
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());
            ps.setBoolean(5, cliente.isActivo());

            ps.executeUpdate();

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                    "Identificación duplicada", e);
            }

            throw new IllegalStateException(
                "Error al registrar cliente: " + e.getMessage(), e);
        }
    }

    // Buscar cliente por identificación
    public Cliente buscar(String id) {

        String sql = """
            SELECT * FROM CLIENTES
            WHERE IDENTIFICACION = ?
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, normalizar(id));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return convertirCliente(rs);
                }
            }

            return null;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al buscar cliente: " + e.getMessage(), e);
        }
    }

    // Listar todos los clientes
    public List<Cliente> listar() {

        List<Cliente> clientes = new ArrayList<>();

        String sql = """
            SELECT * FROM CLIENTES
            ORDER BY NOMBRE
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(convertirCliente(rs));
            }

            return clientes;

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al listar clientes: " + e.getMessage(), e);
        }
    }

    // Actualizar datos y estado del cliente
    public void actualizar(Cliente cliente) {

        String sql = """
            UPDATE CLIENTES
            SET NOMBRE = ?, CORREO = ?,
                TELEFONO = ?, ACTIVO = ?
            WHERE IDENTIFICACION = ?
            """;

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getCorreo());
            ps.setString(3, cliente.getTelefono());
            ps.setBoolean(4, cliente.isActivo());
            ps.setString(5, normalizar(cliente.getIdentificacion()));

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new IllegalArgumentException(
                    "Cliente no encontrado");
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al actualizar cliente: " + e.getMessage(), e);
        }
    }

    // Convertir un registro SQL en un objeto Cliente
    private Cliente convertirCliente(ResultSet rs)
            throws SQLException {

        Cliente cliente = new Cliente(
            rs.getString("IDENTIFICACION"),
            rs.getString("NOMBRE"),
            rs.getString("CORREO"),
            rs.getString("TELEFONO")
        );

        cliente.setActivo(rs.getBoolean("ACTIVO"));

        return cliente;
    }

    // Normalizar identificaciones
    private String normalizar(String id) {

        return id.trim().toUpperCase(Locale.ROOT);
    }
}
