package sgcc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
            "jdbc:derby:SGCC_DB;create=true";

    public static Connection conectar()
            throws SQLException {

        return DriverManager.getConnection(URL);
    }

    public static void main(String[] args) {

        try (Connection conexion = conectar()) {

            System.out.println(
                "Conexion exitosa con Apache Derby.");

            System.out.println(
                "Base de datos SGCC_DB disponible.");

        } catch (SQLException e) {

            System.err.println(
                "Error de conexion: " + e.getMessage());

        }
    }
}
