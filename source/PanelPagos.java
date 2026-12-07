import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

public class PanelPagos extends JPanel {
    private final GestorUsuarios usuarios;
    private final GestorPagos gestor;
    private final VentanaPrincipal ventana;

    // Indicadores de arriba (KPI): recaudado, pendiente y reembolsado.
    private final JLabel lblRecaudado = Estilo.titulo("S/ 0.00", 22, Estilo.TEXTO);
    private final JLabel lblPendiente = Estilo.titulo("S/ 0.00", 22, Estilo.TEXTO);
    private final JLabel lblReembolsado = Estilo.titulo("S/ 0.00", 22, Estilo.TEXTO);
    private final JLabel lblIndicadores = new JLabel("Indicadores");
    private final JPanel panelKpi = new JPanel(new GridLayout(1, 3, 12, 0));

    private final JComboBox<String> cboFiltro = new JComboBox<>(GestorPagos.FILTROS);
    private final JButton btnFiltrar = Estilo.botonSuave("Filtrar");
    private final JButton btnRegistrar = Estilo.boton("Registrar pago");
    private final JButton btnReporte = Estilo.boton("Exportar reporte de caja");
    private final JPanel listaFilas = new JPanel(new GridLayout(0, 1, 0, 8));

    public PanelPagos(GestorUsuarios usuarios, GestorPagos gestor, VentanaPrincipal ventana) {
        this.usuarios = usuarios;
        this.gestor = gestor;
        this.ventana = ventana;
        setLayout(new BorderLayout(0, 8));
        setBackground(Estilo.FONDO);

        lblIndicadores.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblIndicadores.setForeground(Estilo.GUINDA);
        panelKpi.setBackground(Estilo.FONDO);
        panelKpi.add(crearKpi("Total recaudado", lblRecaudado, Estilo.VERDE));
        panelKpi.add(crearKpi("Saldo pendiente", lblPendiente, Estilo.AMBAR));
        panelKpi.add(crearKpi("Total reembolsado", lblReembolsado, Estilo.CELESTE));

        JPanel bloqueKpi = new JPanel(new BorderLayout(0, 6));
        bloqueKpi.setBackground(Estilo.FONDO);
        bloqueKpi.add(lblIndicadores, BorderLayout.NORTH);
        bloqueKpi.add(panelKpi, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        botones.setBackground(Estilo.FONDO);
        botones.add(Estilo.negrita("Mostrar:"));
        botones.add(cboFiltro);
        botones.add(btnFiltrar);
        botones.add(btnRegistrar);
        botones.add(btnReporte);

        JPanel norte = new JPanel(new BorderLayout(0, 6));
        norte.setBackground(Estilo.FONDO);
        norte.add(bloqueKpi, BorderLayout.NORTH);
        norte.add(botones, BorderLayout.CENTER);
        add(norte, BorderLayout.NORTH);

        listaFilas.setBackground(Estilo.FONDO);
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setBackground(Estilo.FONDO);
        envoltorio.add(listaFilas, BorderLayout.NORTH);
        add(envoltorio, BorderLayout.CENTER);

        btnFiltrar.addActionListener(new AccionFiltrar());
        btnRegistrar.addActionListener(new AccionRegistrar());
        btnReporte.addActionListener(new AccionReporte());

        refrescar();
    }

    private JPanel crearKpi(String titulo, JLabel valor, Color fondo) {
        JLabel etiqueta = new JLabel(titulo, SwingConstants.CENTER);
        etiqueta.setForeground(Estilo.TEXTO);
        JPanel texto = new JPanel(new GridLayout(2, 1, 0, 2));
        texto.setBackground(fondo);
        texto.add(etiqueta);
        texto.add(valor);
        JPanel kpi = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        kpi.setBackground(fondo);
        kpi.add(texto);
        return kpi;
    }

    private void mostrarError(RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo completar", JOptionPane.WARNING_MESSAGE);
    }

    public void registrarPago() {
        ArrayList<Persona> personas = usuarios.getPersonasActivas();
        if (personas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay personas activas para registrar un pago.");
            return;
        }
        JComboBox<Persona> cboPersona = new JComboBox<>(personas.toArray(new Persona[0]));
        JComboBox<ConceptoPago> cboConcepto = new JComboBox<>(gestor.getConceptos().toArray(new ConceptoPago[0]));
        JComboBox<String> cboMetodo = new JComboBox<>(Pago.METODOS);
        JTextField txtLimite = new JTextField(10);
        JRadioButton rbPendiente = new JRadioButton("Queda PENDIENTE", true);
        JRadioButton rbCobrar = new JRadioButton("Cobrar ahora (PAGADO)");
        ButtonGroup grupoEstado = new ButtonGroup();
        grupoEstado.add(rbPendiente);
        grupoEstado.add(rbCobrar);
        JPanel panelEstado = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        panelEstado.add(rbPendiente);
        panelEstado.add(rbCobrar);

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 6));
        form.add(new JLabel("Persona:"));
        form.add(cboPersona);
        form.add(new JLabel("Concepto:"));
        form.add(cboConcepto);
        form.add(new JLabel("Metodo de pago:"));
        form.add(cboMetodo);
        form.add(new JLabel("Fecha limite dd/MM/yyyy (opcional):"));
        form.add(txtLimite);
        form.add(new JLabel("Estado inicial:"));
        form.add(panelEstado);

        // Si la fecha limite esta mal, el campo se pinta de rojo y el formulario vuelve a salir.
        while (true) {
            int op = JOptionPane.showConfirmDialog(this, form, "Registrar pago",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (op != JOptionPane.OK_OPTION) return;
            String limite = txtLimite.getText().trim();
            boolean fechaMal = !limite.isEmpty()
                    && (!ValidadorFormatos.validarFecha(limite)
                        || ValidadorFormatos.compararFechas(limite, ValidadorFormatos.hoy()) < 0);
            txtLimite.setBackground(fechaMal ? Estilo.ERROR : Color.WHITE);
            if (!fechaMal) break;
        }

        Persona persona = (Persona) cboPersona.getSelectedItem();
        ConceptoPago concepto = (ConceptoPago) cboConcepto.getSelectedItem();
        if (gestor.existeDuplicado(persona, concepto)) {
            int seguir = JOptionPane.showConfirmDialog(this,
                    persona.getNombres() + " ya tiene un pago PENDIENTE o PAGADO de \"" + concepto.getNombre()
                    + "\".\nRegistrar otro de todos modos?",
                    "Posible duplicado", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (seguir != JOptionPane.YES_OPTION) return;
        }

        try {
            Pago pago = gestor.registrarPago(persona, concepto, (String) cboMetodo.getSelectedItem(),
                    txtLimite.getText(), rbCobrar.isSelected());
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, "Pago registrado como " + pago.getEtiquetaEstado() + ":\n" + pago);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    public void procesarPago(Pago pago) {
        Object eleccion = JOptionPane.showInputDialog(this, "Metodo de pago para " + pago.getCodigo() + ":",
                "Procesar pago", JOptionPane.QUESTION_MESSAGE, null, Pago.METODOS,
                Pago.METODO_EFECTIVO);
        if (eleccion == null) return;
        String metodo = (String) eleccion;

        try {
            String mensaje = gestor.procesarPago(pago, metodo);
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    // Ventana que usan anular y reembolsar: arriba el resumen del pago y abajo el motivo (opcional).
    // Devuelve null si se cancela.
    private String pedirMotivo(Pago pago, String titulo) {
        JPanel resumen = new JPanel(new GridLayout(3, 1));
        resumen.add(new JLabel("Codigo: " + pago.getCodigo()));
        resumen.add(new JLabel("Titular: " + pago.getNombrePersona()));
        resumen.add(new JLabel("Monto: S/ " + String.format("%.2f", pago.getMonto())));
        // Varias lineas: JTextArea con salto de linea automatico.
        JTextArea txtMotivo = new JTextArea(4, 25);
        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);
        JPanel motivo = new JPanel(new BorderLayout(0, 4));
        motivo.add(new JLabel("Motivo / Observacion (opcional)"), BorderLayout.NORTH);
        motivo.add(txtMotivo, BorderLayout.CENTER);
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.add(resumen, BorderLayout.NORTH);
        panel.add(motivo, BorderLayout.SOUTH);

        int op = JOptionPane.showConfirmDialog(this, panel, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) return null;
        // El motivo se guarda en una sola linea.
        return txtMotivo.getText().trim().replaceAll("\\s+", " ");
    }

    public void anularPago(Pago pago) {
        String motivo = pedirMotivo(pago, "Anular pago");
        if (motivo == null) return;
        try {
            String mensaje = gestor.anularPago(pago, motivo);
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    public void reembolsarPago(Pago pago) {
        String motivo = pedirMotivo(pago, "Solicitar reembolso");
        if (motivo == null) return;
        try {
            String mensaje = gestor.solicitarReembolso(pago, motivo);
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    // Boton "Pendiente" (solo administrador): aceptar, rechazar o dejar la solicitud como esta.
    public void resolverReembolso(Pago pago) {
        String detalle = "Solicitud de reembolso\n\n"
                + "Codigo: " + pago.getCodigo() + "\n"
                + "Titular: " + pago.getNombrePersona() + "\n"
                + "Monto: S/ " + String.format("%.2f", pago.getMonto()) + "\n"
                + "Motivo: " + pago.getMotivoReembolso();
        String[] opciones = {"Aceptar", "Rechazar", "Seguir pendiente"};
        int eleccion = JOptionPane.showOptionDialog(this, detalle, "Resolver reembolso",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[2]);
        if (eleccion != 0 && eleccion != 1) return;
        try {
            String mensaje = gestor.resolverReembolso(pago, eleccion == 0);
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    // Aplazar: pide solo la nueva fecha limite.
    public void aplazarPago(Pago pago) {
        String inicial = pago.getFechaLimite() == null ? "" : pago.getFechaLimite();
        String fecha = JOptionPane.showInputDialog(this, "Nueva fecha limite (dd/MM/yyyy):", inicial);
        if (fecha == null) return;
        try {
            String mensaje = gestor.aplazarPago(pago, fecha);
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, mensaje);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    // Boton "Constancia": generar el TXT, generar el HTML o leer el TXT ya generado.
    public void exportarConstancia(Pago pago) {
        String[] opciones = {"Generar TXT", "Generar HTML", "Ver constancia"};
        int eleccion = JOptionPane.showOptionDialog(this, "Constancia " + pago.getCodigo(), "Constancia",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);
        try {
            if (eleccion == 0) {
                JOptionPane.showMessageDialog(this, "Constancia generada: " + gestor.exportarConstancia(pago));
            } else if (eleccion == 1) {
                JOptionPane.showMessageDialog(this, "Constancia generada: " + gestor.exportarConstanciaHtml(pago));
            } else if (eleccion == 2) {
                verConstancia(pago);
            }
        } catch (IllegalStateException ex) {
            mostrarError(ex);
        }
    }

    // Lee el archivo de texto de la constancia y lo muestra en un JTextArea de solo lectura.
    private void verConstancia(Pago pago) {
        String texto = "";
        int lineas = 0;
        for (String fila : gestor.leerConstancia(pago)) {
            texto += fila + "\n";
            lineas++;
        }
        JTextArea area = new JTextArea(texto, lineas + 1, 32);
        area.setEditable(false);
        area.setBackground(Estilo.FONDO);
        area.setForeground(Estilo.TEXTO);
        JOptionPane.showMessageDialog(this, area, "Constancia " + pago.getCodigo(),
                JOptionPane.PLAIN_MESSAGE);
    }

    // Color de la franja de la izquierda segun el estado del pago.
    private Color colorEstado(Pago p) {
        if (Pago.ESTADO_PAGADO.equals(p.getEstado())) return Estilo.VERDE;
        if (Pago.ESTADO_REEMBOLSADO.equals(p.getEstado())) return Estilo.CELESTE;
        if (Pago.ESTADO_ANULADO.equals(p.getEstado())) return Estilo.ERROR;
        return p.estaVencido() ? Estilo.CORAL : Estilo.AMBAR;
    }

    // Una fila por pago: franja de color, datos del pago y los botones que el rol puede usar.
    private JPanel crearFila(Pago p) {
        Rol rol = usuarios.getRolSesion();
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setBackground(Color.WHITE);

        JPanel franja = new JPanel(new GridLayout(1, 1));
        franja.setBackground(colorEstado(p));
        franja.add(new JLabel("      "));
        fila.add(franja, BorderLayout.WEST);

        JLabel linea1 = Estilo.negrita(p.getCodigo() + "  |  " + p.getConcepto().getNombre()
                + "  |  S/ " + String.format("%.2f", p.getMonto()) + "  |  " + p.getEtiquetaEstado());
        JLabel linea2 = Estilo.normal(p.getNombrePersona() + " (DNI " + p.getDniPersona() + ")"
                + "  |  Metodo: " + p.getMetodoPago());
        String extra = "";
        if (Pago.ESTADO_ANULADO.equals(p.getEstado())) extra = "  |  Motivo: " + p.getMotivo();
        if (p.isSolicitudReembolso()) extra = "  |  Reembolso solicitado";
        JLabel linea3 = Estilo.detalle("Registro: " + p.getFecha()
                + "  |  Limite: " + (p.getFechaLimite() == null ? "-" : p.getFechaLimite())
                + "  |  Operador: " + p.getRegistradoPor() + extra);
        JPanel textos = new JPanel(new GridLayout(3, 1, 0, 2));
        textos.setBackground(Color.WHITE);
        textos.add(linea1);
        textos.add(linea2);
        textos.add(linea3);
        fila.add(textos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 18));
        botones.setBackground(Color.WHITE);
        if (Pago.ESTADO_PENDIENTE.equals(p.getEstado())) {
            if (rol.puedeProcesarPago()) botones.add(crearBoton(Estilo.boton("Procesar"), p, "procesar"));
            if (rol.puedeAnularPago()) botones.add(crearBoton(Estilo.botonSuave("Anular"), p, "anular"));
            if (rol.puedeAplazarPago()) botones.add(crearBoton(Estilo.botonSuave("Aplazar"), p, "aplazar"));
        } else if (Pago.ESTADO_PAGADO.equals(p.getEstado())) {
            botones.add(crearBoton(Estilo.boton("Constancia"), p, "constancia"));
            if (p.isSolicitudReembolso()) {
                if (rol.puedeAprobarReembolso()) botones.add(crearBoton(Estilo.boton("Pendiente"), p, "resolver"));
            } else if (gestor.puedeSolicitarReembolso(p)) {
                botones.add(crearBoton(Estilo.botonSuave("Reembolsar"), p, "reembolsar"));
            }
        }
        fila.add(botones, BorderLayout.EAST);
        return fila;
    }

    private JButton crearBoton(JButton boton, Pago pago, String accion) {
        boton.addActionListener(new AccionFila(pago, accion));
        return boton;
    }

    // Recarga los indicadores y la lista segun el rol y el filtro elegido.
    public void refrescar() {
        Rol rol = usuarios.getRolSesion();
        lblRecaudado.setText("S/ " + String.format("%.2f", gestor.totalRecaudado()));
        lblPendiente.setText("S/ " + String.format("%.2f", gestor.saldoPendiente()));
        lblReembolsado.setText("S/ " + String.format("%.2f", gestor.totalReembolsado()));
        lblIndicadores.setText(rol.puedeVerTodo() ? "Indicadores globales" : "Mis indicadores");

        listaFilas.removeAll();
        for (Pago p : gestor.getPagos((String) cboFiltro.getSelectedItem())) {
            listaFilas.add(crearFila(p));
        }
        listaFilas.revalidate();
        listaFilas.repaint();

        btnRegistrar.setEnabled(rol.puedeRegistrarPago());
        btnReporte.setVisible(rol.puedeVerTodo());
    }

    private class AccionFiltrar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refrescar();
        }
    }

    private class AccionRegistrar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            registrarPago();
        }
    }

    private class AccionReporte implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                String archivo = gestor.exportarReporteCaja();
                JOptionPane.showMessageDialog(PanelPagos.this, "Reporte generado: " + archivo);
            } catch (IllegalStateException ex) {
                mostrarError(ex);
            }
        }
    }

    private class AccionFila implements ActionListener {
        private final Pago pago;
        private final String accion;

        AccionFila(Pago pago, String accion) {
            this.pago = pago;
            this.accion = accion;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (accion.equals("procesar")) {
                procesarPago(pago);
            } else if (accion.equals("anular")) {
                anularPago(pago);
            } else if (accion.equals("aplazar")) {
                aplazarPago(pago);
            } else if (accion.equals("constancia")) {
                exportarConstancia(pago);
            } else if (accion.equals("reembolsar")) {
                reembolsarPago(pago);
            } else if (accion.equals("resolver")) {
                resolverReembolso(pago);
            }
        }
    }
}
