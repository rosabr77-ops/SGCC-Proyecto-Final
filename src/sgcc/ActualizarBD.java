
package sgcc;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class ActualizarBD {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try (Statement st = conexion.createStatement()) {

                st.executeUpdate(
                    "ALTER TABLE PAGOS "
                    + "ALTER COLUMN ID SET DATA TYPE VARCHAR(36)"
                );

                st.executeUpdate(
                    "ALTER TABLE PAGOS "
                    + "ALTER COLUMN REFERENCIA NOT NULL"
                );

                conexion.commit();

                System.out.println(
                    "Campo ID actualizado a VARCHAR(36).");

                System.out.println(
                    "Campo REFERENCIA establecido como obligatorio.");

                System.out.println(
                    "Base de datos actualizada correctamente.");

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {

            throw new IllegalStateException(
                "Error al actualizar la base de datos: "
                + e.getMessage(), e);
        }
    }
}
