
package sgcc;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class VentanaPrincipal extends JFrame {

    private final ServicioRemoto servicio;
    private final AccesoSesion acceso;

    private final JTabbedPane tabs = new JTabbedPane();

    private final DefaultTableModel tablaClientes =
            modelo("Identificación", "Nombre",
                    "Correo", "Teléfono");

    private final DefaultTableModel tablaFacturas =
            modelo("Número", "Cliente", "Tipo",
                    "Vencimiento", "Monto", "Saldo", "Estado");

    private final DefaultTableModel tablaPagos =
            modelo("Factura", "Fecha", "Referencia", "Monto");

    private final JTextArea resumen = new JTextArea();

    public VentanaPrincipal(ServicioRemoto servicio,
            AccesoSesion acceso) {

        super("SGCC - Gestión de cuentas por cobrar");

        this.servicio = servicio;
        this.acceso = acceso;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        tabs.addTab("Inicio", inicio());
        tabs.addTab("Clientes", clientes());
        tabs.addTab("Facturas", facturas());
        tabs.addTab("Pagos", pagos());
        tabs.addTab("Reportes", reportes());

        add(tabs, BorderLayout.CENTER);

        JButton salir = new JButton("Cerrar sesión");

        salir.addActionListener(e -> {

            try {
                servicio.cerrarSesion();
            } catch (Exception ex) {
                aviso(ex);
            } finally {
                dispose();
                Main.mostrarLogin();
            }
        });

        add(salir, BorderLayout.SOUTH);

        ejecutar(this::actualizar);
    }

    private static DefaultTableModel modelo(String... columnas) {

        return new DefaultTableModel(columnas, 0) {

            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
    }

    private JPanel panel() {

        JPanel p = new JPanel(new BorderLayout(8, 8));

        p.setBorder(BorderFactory.createEmptyBorder(
                12, 12, 12, 12));

        return p;
    }

    private JPanel formulario() {

        return new JPanel(new GridLayout(0, 2, 8, 8));
    }

    private void campo(JPanel p, String etiqueta,
            JComponent componente) {

        p.add(new JLabel(etiqueta));
        p.add(componente);
    }

    private void aviso(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "SGCC - Validación",
                JOptionPane.WARNING_MESSAGE);
    }

    private void ejecutar(Runnable accion) {

        try {
            accion.run();
        } catch (Exception ex) {
            aviso(ex);
        }
    }

    private void mensaje(String texto) {

        JOptionPane.showMessageDialog(this, texto);
    }

    // PESTAÑA INICIO

    private JPanel inicio() {

        JPanel p = panel();

        JLabel titulo = new JLabel(
                "Sistema de Gestión de Cuentas por Cobrar",
                SwingConstants.CENTER);

        titulo.setFont(titulo.getFont()
                .deriveFont(Font.BOLD, 22f));

        p.add(titulo, BorderLayout.NORTH);

        JTextArea texto = new JTextArea(
                "Bienvenido/a al SGCC.\n\n"
                + "Arquitectura: Cliente-Servidor.\n"
                + "Comunicación: TCP/IP.\n"
                + "Puerto: 5051.\n"
                + "Base de datos: Apache Derby.\n"
                + "Moneda de referencia: CRC (₡).\n\n"
                + "Utilice las pestañas para gestionar "
                + "clientes, facturas, pagos y reportes.");

        texto.setEditable(false);
        texto.setFont(texto.getFont().deriveFont(16f));

        p.add(texto, BorderLayout.CENTER);

        return p;
    }

    // PESTAÑA CLIENTES

    private JPanel clientes() {

        JPanel p = panel();
        JPanel f = formulario();

        JTextField id = new JTextField();
        JTextField nombre = new JTextField();
        JTextField correo = new JTextField();
        JTextField telefono = new JTextField();

        campo(f, "Identificación", id);
        campo(f, "Nombre", nombre);
        campo(f, "Correo", correo);
        campo(f, "Teléfono", telefono);

        JButton agregar = new JButton("Registrar cliente");
        JButton buscar = new JButton("Buscar cliente");
        JButton editar = new JButton("Actualizar cliente");
        JButton limpiar = new JButton("Limpiar campos");

        f.add(agregar);
        f.add(buscar);
        f.add(editar);
        f.add(limpiar);

        agregar.addActionListener(e -> ejecutar(() -> {

            Cliente c = new Cliente(
                    id.getText(),
                    nombre.getText(),
                    correo.getText(),
                    telefono.getText());

            servicio.agregarCliente(c);

            mensaje("Cliente registrado correctamente");

            actualizar();
        }));

        buscar.addActionListener(e -> ejecutar(() -> {

            Cliente c = servicio.buscarCliente(id.getText());

            if (c == null) {
                throw new IllegalArgumentException(
                        "Cliente no encontrado");
            }

            nombre.setText(c.getNombre());
            correo.setText(c.getCorreo());
            telefono.setText(c.getTelefono());
        }));

        editar.addActionListener(e -> ejecutar(() -> {

            Cliente c = servicio.buscarCliente(id.getText());

            if (c == null) {
                throw new IllegalArgumentException(
                        "Cliente no encontrado");
            }

            c.actualizarDatos(
                    nombre.getText(),
                    correo.getText(),
                    telefono.getText());

            servicio.actualizarCliente(c);

            mensaje("Cliente actualizado correctamente");

            actualizar();
        }));

        limpiar.addActionListener(e -> {

            id.setText("");
            nombre.setText("");
            correo.setText("");
            telefono.setText("");
        });

        p.add(f, BorderLayout.NORTH);

        p.add(new JScrollPane(new JTable(tablaClientes)),
                BorderLayout.CENTER);

        return p;
    }

    // PESTAÑA FACTURAS

    private JPanel facturas() {

        JPanel p = panel();
        JPanel f = formulario();

        JTextField numero = new JTextField();
        JTextField cliente = new JTextField();

        JTextField emision = new JTextField(
                LocalDate.now().toString());

        JTextField vencimiento = new JTextField(
                LocalDate.now().plusDays(30).toString());

        JTextField monto = new JTextField();

        JComboBox<String> tipo = new JComboBox<>(
                new String[]{"Crédito", "Contado"});

        campo(f, "Número de factura", numero);
        campo(f, "Identificación cliente", cliente);
        campo(f, "Emisión (AAAA-MM-DD)", emision);
        campo(f, "Vencimiento (AAAA-MM-DD)", vencimiento);
        campo(f, "Monto (CRC)", monto);
        campo(f, "Tipo de factura", tipo);

        JButton crear = new JButton("Crear factura");
        JButton refrescar = new JButton("Actualizar consulta");

        f.add(crear);
        f.add(refrescar);

        crear.addActionListener(e -> ejecutar(() -> {

            if (servicio.buscarCliente(
                    cliente.getText()) == null) {

                throw new IllegalArgumentException(
                        "Primero registre el cliente");
            }

            LocalDate fechaEmision =
                    LocalDate.parse(emision.getText());

            BigDecimal importe =
                    new BigDecimal(monto.getText());

            Factura nueva;

            if ("Contado".equals(tipo.getSelectedItem())) {

                nueva = new FacturaContado(
                        numero.getText(),
                        cliente.getText(),
                        fechaEmision,
                        importe);

            } else {

                nueva = new FacturaCredito(
                        numero.getText(),
                        cliente.getText(),
                        fechaEmision,
                        LocalDate.parse(vencimiento.getText()),
                        importe);
            }

            servicio.crearFactura(nueva);

            mensaje("Factura registrada correctamente");

            actualizar();
        }));

        refrescar.addActionListener(
                e -> ejecutar(this::actualizar));

        p.add(f, BorderLayout.NORTH);

        p.add(new JScrollPane(new JTable(tablaFacturas)),
                BorderLayout.CENTER);

        return p;
    }

    // PESTAÑA PAGOS

    private JPanel pagos() {

        JPanel p = panel();
        JPanel f = formulario();

        JTextField numero = new JTextField();
        JTextField referencia = new JTextField();
        JTextField monto = new JTextField();

        JLabel saldo = new JLabel("Saldo: -");

        campo(f, "Número de factura", numero);
        campo(f, "Referencia", referencia);
        campo(f, "Monto del pago", monto);

        JButton consultar = new JButton("Consultar saldo");
        JButton aplicar = new JButton("Aplicar pago");

        f.add(saldo);
        f.add(consultar);
        f.add(aplicar);
        f.add(new JLabel(""));

        consultar.addActionListener(e -> ejecutar(() -> {

            Factura factura = servicio.buscarFactura(
                    numero.getText());

            if (factura == null) {

                saldo.setText("Factura no encontrada");

            } else {

                saldo.setText("Saldo: ₡"
                        + factura.calcularSaldo());
            }
        }));

        aplicar.addActionListener(e -> ejecutar(() -> {

            Factura factura = servicio.buscarFactura(
                    numero.getText());

            if (factura == null) {

                throw new IllegalArgumentException(
                        "Factura no encontrada");
            }

            servicio.aplicarPago(
                    factura.getNumero(),
                    new BigDecimal(monto.getText()),
                    referencia.getText());

            Factura actualizada = servicio.buscarFactura(
                    factura.getNumero());

            saldo.setText("Saldo: ₡"
                    + actualizada.calcularSaldo());

            mensaje("Pago aplicado correctamente");

            actualizar();
        }));

        p.add(f, BorderLayout.NORTH);

        p.add(new JScrollPane(new JTable(tablaPagos)),
                BorderLayout.CENTER);

        return p;
    }

    // PESTAÑA REPORTES

    private JPanel reportes() {

        JPanel p = panel();

        resumen.setEditable(false);

        resumen.setFont(new Font(
                Font.MONOSPACED, Font.PLAIN, 14));

        JButton actualizar = new JButton("Actualizar reporte");

        actualizar.addActionListener(
                e -> ejecutar(this::actualizar));

        p.add(actualizar, BorderLayout.NORTH);

        p.add(new JScrollPane(resumen),
                BorderLayout.CENTER);

        return p;
    }

    // ACTUALIZACIÓN DE INFORMACIÓN

    private void actualizar() {

        List<Cliente> clientes = servicio.listarClientes();
        List<Factura> facturas = servicio.listarFacturas();

        tablaClientes.setRowCount(0);

        for (Cliente c : clientes) {

            tablaClientes.addRow(new Object[]{
                c.getIdentificacion(),
                c.getNombre(),
                c.getCorreo(),
                c.getTelefono()
            });
        }

        tablaFacturas.setRowCount(0);
        tablaPagos.setRowCount(0);

        BigDecimal saldoTotal = BigDecimal.ZERO;
        int vencidas = 0;

        StringBuilder detalle = new StringBuilder();

        for (Factura f : facturas) {

            tablaFacturas.addRow(new Object[]{
                f.getNumero(),
                f.getClienteId(),
                f.getTipo(),
                f.getVencimiento(),
                f.getMontoOriginal(),
                f.calcularSaldo(),
                f.getEstado()
            });

            saldoTotal = saldoTotal.add(f.calcularSaldo());

            if (f.estaVencida()) {
                vencidas++;
            }

            for (Pago pago : servicio.listarPagos(
                    f.getNumero())) {

                tablaPagos.addRow(new Object[]{
                    pago.getFactura(),
                    pago.getFecha(),
                    pago.getReferencia(),
                    pago.getMonto()
                });
            }

            detalle.append(f.getNumero())
                    .append(" | ")
                    .append(f.getEstado())
                    .append(" | Saldo ₡")
                    .append(f.calcularSaldo())
                    .append(" | Días mora: ")
                    .append(f.calcularDiasMora())
                    .append('\n');
        }

        resumen.setText(
                "REPORTE DE CARTERA\n\n"
                + "Total clientes: " + clientes.size() + "\n"
                + "Total facturas: " + facturas.size() + "\n"
                + "Saldo pendiente: ₡" + saldoTotal + "\n"
                + "Facturas vencidas: " + vencidas + "\n\n"
                + detalle.toString());
    }
}
