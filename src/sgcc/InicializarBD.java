
package sgcc;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializarBD {

    public static void inicializar() throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try (Statement st = conexion.createStatement()) {

                crearTabla(st, "CLIENTES", """
                    CREATE TABLE CLIENTES (
                        IDENTIFICACION VARCHAR(30) PRIMARY KEY,
                        NOMBRE VARCHAR(150) NOT NULL,
                        CORREO VARCHAR(150) NOT NULL,
                        TELEFONO VARCHAR(30) NOT NULL,
                        ACTIVO BOOLEAN DEFAULT TRUE NOT NULL
                    )
                    """);

                crearTabla(st, "FACTURAS", """
                    CREATE TABLE FACTURAS (
                        NUMERO VARCHAR(30) PRIMARY KEY,
                        CLIENTE_ID VARCHAR(30) NOT NULL,
                        EMISION DATE NOT NULL,
                        VENCIMIENTO DATE NOT NULL,
                        MONTO_ORIGINAL DECIMAL(18,2) NOT NULL,
                        PAGADO DECIMAL(18,2) DEFAULT 0 NOT NULL,
                        TIPO VARCHAR(20) NOT NULL,
                        FOREIGN KEY (CLIENTE_ID)
                            REFERENCES CLIENTES(IDENTIFICACION),
                        CHECK (MONTO_ORIGINAL > 0),
                        CHECK (PAGADO >= 0),
                        CHECK (PAGADO <= MONTO_ORIGINAL),
                        CHECK (VENCIMIENTO >= EMISION)
                    )
                    """);

                crearTabla(st, "PAGOS", """
                    CREATE TABLE PAGOS (
                        ID VARCHAR(36) PRIMARY KEY,
                        FACTURA VARCHAR(30) NOT NULL,
                        FECHA DATE NOT NULL,
                        MONTO DECIMAL(18,2) NOT NULL,
                        REFERENCIA VARCHAR(100) NOT NULL,
                        FOREIGN KEY (FACTURA)
                            REFERENCES FACTURAS(NUMERO),
                        CHECK (MONTO > 0)
                    )
                    """);

                crearTabla(st, "USUARIOS", """
                    CREATE TABLE USUARIOS (
                        NOMBRE_USUARIO VARCHAR(50) PRIMARY KEY,
                        ROL VARCHAR(20) NOT NULL,
                        SAL VARCHAR(100) NOT NULL,
                        HASH_CLAVE VARCHAR(256) NOT NULL,
                        ACTIVO BOOLEAN DEFAULT TRUE NOT NULL
                    )
                    """);

                conexion.commit();

                System.out.println(
                    "Base de datos inicializada correctamente.");

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }
        }
    }

    private static void crearTabla(
            Statement st, String nombre, String sql)
            throws SQLException {

        try {

            st.executeUpdate(sql);

            System.out.println(
                "Tabla " + nombre + " creada correctamente.");

        } catch (SQLException e) {

            if ("X0Y32".equals(e.getSQLState())) {

                System.out.println(
                    "Tabla " + nombre + " ya existe.");

            } else {
                throw e;
            }
        }
    }

    public static void main(String[] args) {

        try {

            inicializar();

        } catch (SQLException e) {

            System.err.println(
                "Error al inicializar la base de datos: "
                + e.getMessage());

            e.printStackTrace();
        }
    }
}
