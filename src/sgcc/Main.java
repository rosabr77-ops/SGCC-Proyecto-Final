package sgcc;

import javax.swing.*;import java.awt.*;import java.nio.file.*;
public class Main {private static final Path ARCHIVO=Paths.get(System.getProperty("user.home"),"sgcc_datos.dat");
 public static void main(String[] args){SwingUtilities.invokeLater(()->{try{mostrarLogin(Datos.cargar(ARCHIVO),ARCHIVO);}catch(Exception ex){JOptionPane.showMessageDialog(null,ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);}});}
 public static void mostrarLogin(Datos datos,Path archivo){JPanel p=new JPanel(new GridLayout(2,2,8,8));JTextField usuario=new JTextField("admin");JPasswordField clave=new JPasswordField();p.add(new JLabel("Usuario"));p.add(usuario);p.add(new JLabel("Contraseña"));p.add(clave);int op=JOptionPane.showConfirmDialog(null,p,"SGCC - Inicio de sesión",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);if(op!=JOptionPane.OK_OPTION)return;Usuario u=datos.autenticacion.iniciarSesion(usuario.getText(),clave.getPassword());if(u==null){JOptionPane.showMessageDialog(null,"Credenciales inválidas");mostrarLogin(datos,archivo);}else new VentanaPrincipal(datos,u,archivo).setVisible(true);}
}