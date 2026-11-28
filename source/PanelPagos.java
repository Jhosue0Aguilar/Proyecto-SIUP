import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class PanelPagos extends JPanel {
    private final GestorPagos gestor;
    private final DefaultTableModel modeloTabla;
    private final JTable tabla;
    // Pagos mostrados, en el mismo orden que las filas de la tabla.
    private List<Pago> pagosVisibles = new ArrayList<>();

    private final JButton btnRegistrar = new JButton("Registrar pago");
    private final JButton btnProcesar = new JButton("Procesar");
    private final JButton btnAnular = new JButton("Anular");
    private final JButton btnReembolsar = new JButton("Reembolsar");
    private final JButton btnComprobante = new JButton("Ver comprobante");

    public PanelPagos(GestorPagos gestor) {
        this.gestor = gestor;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modeloTabla = new DefaultTableModel(
                new String[]{"N°", "Fecha", "Persona", "Concepto", "Monto (S/)", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarBotones();
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(btnRegistrar);
        botones.add(btnProcesar);
        botones.add(btnAnular);
        botones.add(btnReembolsar);
        botones.add(btnComprobante);
        add(botones, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrarPago());
        btnProcesar.addActionListener(e -> procesarPago());
        btnAnular.addActionListener(e -> anularPago());
        btnReembolsar.addActionListener(e -> reembolsarPago());
        btnComprobante.addActionListener(e -> verComprobante());

        refrescar();
    }

    private Pago pagoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0 || fila >= pagosVisibles.size()) return null;
        return pagosVisibles.get(fila);
    }

    private Pago exigirSeleccion() {
        Pago pago = pagoSeleccionado();
        if (pago == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un pago de la tabla.");
        }
        return pago;
    }

    private void mostrarError(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }

    public void registrarPago() {
        JComboBox<Persona> cboPersona = new JComboBox<>(gestor.getPersonas().toArray(new Persona[0]));
        JComboBox<ConceptoPago> cboConcepto = new JComboBox<>(gestor.getConceptos().toArray(new ConceptoPago[0]));
        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.add(new JLabel("Persona:"));
        form.add(cboPersona);
        form.add(new JLabel("Concepto:"));
        form.add(cboConcepto);

        int op = JOptionPane.showConfirmDialog(this, form, "Registrar pago",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) return;

        try {
            Pago pago = gestor.registrarPago((Persona) cboPersona.getSelectedItem(),
                    (ConceptoPago) cboConcepto.getSelectedItem());
            refrescar();
            JOptionPane.showMessageDialog(this, "Pago registrado como PENDIENTE:\n" + pago);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    public void procesarPago() {
        Pago pago = exigirSeleccion();
        if (pago == null) return;
        MetodoPago metodo = new DialogoProcesarPago(SwingUtilities.getWindowAncestor(this)).mostrar();
        if (metodo == null) return;

        try {
            pago.setMetodoPago(metodo);
            String mensaje = pago.procesar();
            gestor.guardarDatos();
            refrescar();
            if (pago.getEstado() == EstadoPago.PAGADO) {
                JOptionPane.showMessageDialog(this, mensaje);
                mostrarComprobante(pago);
            } else {
                JOptionPane.showMessageDialog(this, mensaje, "Rechazado", JOptionPane.WARNING_MESSAGE);
            }
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    public void anularPago() {
        Pago pago = exigirSeleccion();
        if (pago == null) return;
        try {
            String mensaje = pago.anular();
            gestor.guardarDatos();
            refrescar();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    public void reembolsarPago() {
        Pago pago = exigirSeleccion();
        if (pago == null) return;
        String motivo = JOptionPane.showInputDialog(this, "Motivo del reembolso:");
        if (motivo == null || motivo.trim().isEmpty()) return;
        try {
            String mensaje = pago.solicitarReembolso(motivo);
            gestor.guardarDatos();
            refrescar();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    public void verComprobante() {
        Pago pago = exigirSeleccion();
        if (pago == null) return;
        if (pago.getComprobante() == null) {
            JOptionPane.showMessageDialog(this, "Este pago aun no tiene comprobante.");
            return;
        }
        mostrarComprobante(pago);
    }

    private void mostrarComprobante(Pago pago) {
        JTextArea area = new JTextArea(pago.getComprobante().generar(pago));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, area, "Comprobante", JOptionPane.PLAIN_MESSAGE);
    }

    // Recarga la tabla y habilita los botones segun los permisos del rol y el estado del pago.
    public void refrescar() {
        Pago seleccionado = pagoSeleccionado();
        modeloTabla.setRowCount(0);
        pagosVisibles = new ArrayList<>(gestor.getPagos());
        int filaSeleccionada = -1;
        for (int i = 0; i < pagosVisibles.size(); i++) {
            Pago p = pagosVisibles.get(i);
            if (p == seleccionado) filaSeleccionada = i;
            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getFecha(), p.getPersona().getNombres(), p.getConcepto().getNombre(),
                    String.format("%.2f", p.getMonto()), p.getEstado()});
        }
        if (filaSeleccionada >= 0) tabla.setRowSelectionInterval(filaSeleccionada, filaSeleccionada);
        actualizarBotones();
    }

    private void actualizarBotones() {
        Pago p = pagoSeleccionado();
        boolean hayPago = p != null;
        boolean cobrable = hayPago
                && (p.getEstado() == EstadoPago.PENDIENTE || p.getEstado() == EstadoPago.RECHAZADO);

        btnRegistrar.setEnabled(gestor.tienePermiso(Permiso.REGISTRAR_PAGO));
        btnProcesar.setEnabled(cobrable && gestor.tienePermiso(Permiso.PROCESAR_PAGO));
        btnAnular.setEnabled(cobrable && gestor.tienePermiso(Permiso.ANULAR_PAGO));
        btnReembolsar.setEnabled(hayPago && p.getEstado() == EstadoPago.PAGADO
                && gestor.tienePermiso(Permiso.REEMBOLSAR));
        btnComprobante.setEnabled(hayPago && p.getComprobante() != null);
    }
}
