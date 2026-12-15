
package sgcc;

import javax.swing.*;
import java.awt.GridLayout;
import java.util.Arrays;

public class Main {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(Main::mostrarLogin);
    }

    public static void mostrarLogin() {

        ServicioRemoto servicio = new ServicioRemoto();

        JTextField usuario = new JTextField("admin");
        JPasswordField clave = new JPasswordField();

        JPanel panel = new JPanel(
                new GridLayout(2, 2, 8, 8));

        panel.add(new JLabel("Usuario:"));
        panel.add(usuario);

        panel.add(new JLabel("Contraseña:"));
        panel.add(clave);

        while (true) {

            int opcion = JOptionPane.showConfirmDialog(
                    null,
                    panel,
                    "SGCC - Inicio de sesión",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (opcion != JOptionPane.OK_OPTION) {
                clave.setText("");
                return;
            }

            char[] password = clave.getPassword();

            try {

                AccesoSesion acceso =
                        servicio.iniciarSesion(
                                usuario.getText().trim(),
                                new String(password));

                clave.setText("");

                new VentanaPrincipal(
                        servicio, acceso).setVisible(true);

                return;

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        null,
                        ex.getMessage(),
                        "SGCC - Error de acceso",
                        JOptionPane.ERROR_MESSAGE);

                clave.setText("");

            } finally {

                Arrays.fill(password, '\0');
            }
        }
    }
}
