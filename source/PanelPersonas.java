import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class PanelPersonas extends JPanel {
    private GestorUsuarios usuarios;
    private GestorPagos gestor;
    private VentanaPrincipal ventana;

    private JTextField txtBuscar = new JTextField(20);
    private JComboBox<String> cboOrden = new JComboBox<>(GestorUsuarios.ORDENES);
    private JPanel listaFilas = new JPanel(new GridLayout(0, 1, 0, 8));

    private JPanel formulario = new JPanel(new GridLayout(4, 4, 10, 8));
    private JComboBox<String> cboTipo = new JComboBox<>(Persona.TIPOS);
    private JTextField txtNombres = new JTextField();
    private JTextField txtDoc = new JTextField();
    private JLabel lblDato1 = new JLabel("Codigo:");
    private JLabel lblDato2 = new JLabel("Carrera:");
    private JTextField txtDato1 = new JTextField();
    private JTextField txtDato2 = new JTextField();
    private JTextField txtClave = new JTextField();
    private JComboBox<Rol> cboRol = new JComboBox<>();
    private JButton btnRegistrar = Estilo.boton("Registrar persona");

    public PanelPersonas(GestorUsuarios usuarios, GestorPagos gestor, VentanaPrincipal ventana) {
        this.usuarios = usuarios;
        this.gestor = gestor;
        this.ventana = ventana;
        setLayout(new BorderLayout(0, 8));
        setBackground(Estilo.FONDO);

        // Buscador por nombre o DNI.
        JButton btnBuscar = Estilo.boton("Buscar");
        JButton btnLimpiar = Estilo.botonSuave("Limpiar");
        btnBuscar.addActionListener(new AccionBuscar());
        txtBuscar.addActionListener(new AccionBuscar());
        btnLimpiar.addActionListener(new AccionLimpiar());
        cboOrden.addActionListener(new AccionBuscar());
        JPanel buscador = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buscador.setBackground(Estilo.FONDO);
        buscador.add(Estilo.negrita("Buscar por nombre o DNI:"));
        buscador.add(txtBuscar);
        buscador.add(btnBuscar);
        buscador.add(btnLimpiar);
        buscador.add(Estilo.negrita("Ordenar por:"));
        buscador.add(cboOrden);
        add(buscador, BorderLayout.NORTH);

        listaFilas.setBackground(Estilo.FONDO);
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setBackground(Estilo.FONDO);
        envoltorio.add(listaFilas, BorderLayout.NORTH);
        add(envoltorio, BorderLayout.CENTER);

        // Solo un Administrador puede ofrecer el rol Administrador.
        cboRol.addItem(new RolUsuario());
        cboRol.addItem(new RolCajero());
        if (usuarios.getRolSesion().puedeCrearAdmin()) cboRol.addItem(new RolAdministrador());

        // Formulario en 4 filas y 4 columnas: etiqueta, campo, etiqueta, campo.
        formulario.setBackground(Estilo.FONDO);
        formulario.add(new JLabel("Tipo:"));
        formulario.add(cboTipo);
        formulario.add(new JLabel("Nombres:"));
        formulario.add(txtNombres);
        formulario.add(new JLabel("Nro. documento (8 digitos):"));
        formulario.add(txtDoc);
        formulario.add(lblDato1);
        formulario.add(txtDato1);
        formulario.add(lblDato2);
        formulario.add(txtDato2);
        formulario.add(new JLabel("Clave inicial (opcional):"));
        formulario.add(txtClave);
        formulario.add(new JLabel("Rol:"));
        formulario.add(cboRol);
        formulario.add(new JLabel(""));
        formulario.add(btnRegistrar);

        cboTipo.addActionListener(new AccionCambiarTipo());
        btnRegistrar.addActionListener(new AccionRegistrar());

        JLabel tituloForm = new JLabel("Nueva persona");
        tituloForm.setFont(new Font("SansSerif", Font.BOLD, 14));
        tituloForm.setForeground(Estilo.GUINDA);
        JPanel sur = new JPanel(new BorderLayout(0, 6));
        sur.setBackground(Estilo.FONDO);
        sur.add(tituloForm, BorderLayout.NORTH);
        sur.add(formulario, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);

        refrescar();
    }

    // Cambia el nombre de los dos ultimos campos segun el tipo de persona.
    private void cambiarEtiquetas() {
        String tipo = (String) cboTipo.getSelectedItem();
        lblDato1.setText(etiqueta1(tipo));
        lblDato2.setText(etiqueta2(tipo));
    }

    private String etiqueta1(String tipo) {
        if ("Externo".equals(tipo)) return "Empresa:";
        return "Codigo:";
    }

    private String etiqueta2(String tipo) {
        if ("Estudiante".equals(tipo)) return "Carrera:";
        if ("Docente".equals(tipo)) return "Departamento:";
        return "RUC (11 digitos):";
    }

    // Los campos con error se pintan de rojo pastel.
    private void pintar(JTextField campo, boolean error) {
        campo.setBackground(error ? Estilo.ERROR : Color.WHITE);
    }

    public void registrarPersona() {
        String tipo = (String) cboTipo.getSelectedItem();
        boolean malNombres = txtNombres.getText().trim().isEmpty();
        boolean malDoc = !ValidadorFormatos.validarDocumento(txtDoc.getText().trim());
        boolean malDato1 = txtDato1.getText().trim().isEmpty();
        boolean malDato2 = txtDato2.getText().trim().isEmpty()
                || ("Externo".equals(tipo) && !ValidadorFormatos.validarRuc(txtDato2.getText().trim()));
        pintar(txtNombres, malNombres);
        pintar(txtDoc, malDoc);
        pintar(txtDato1, malDato1);
        pintar(txtDato2, malDato2);
        if (malNombres || malDoc || malDato1 || malDato2) {
            JOptionPane.showMessageDialog(this,
                    "Revisa los campos marcados en rojo.\nEl documento debe tener 8 digitos y el RUC 11.",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String clave = txtClave.getText();
        try {
            Persona p = usuarios.registrarPersona(tipo, txtNombres.getText(), txtDoc.getText(),
                    txtDato1.getText(), txtDato2.getText(), clave, (Rol) cboRol.getSelectedItem());
            JOptionPane.showMessageDialog(this,
                    "Persona registrada: " + p.getTipo() + " - " + p.getNombres() + "\n\n"
                    + "Usuario: " + p.getUsuario().getUsuario() + "\n"
                    + "Clave inicial: " + (clave.isEmpty() ? "su nro. de documento" : "la que definiste") + "\n"
                    + "Rol: " + p.getUsuario().getRol().getNombre(),
                    "Persona registrada", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            pintar(txtDoc, ex.getMessage().contains("documento"));
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.WARNING_MESSAGE);
            return;
        }

        txtNombres.setText("");
        txtDoc.setText("");
        txtDato1.setText("");
        txtDato2.setText("");
        txtClave.setText("");
        ventana.refrescarTodo();
    }

    private void editar(Persona p) {
        JTextField txtN = new JTextField(p.getNombres(), 18);
        JTextField txtD1 = new JTextField(p.getDato1());
        JTextField txtD2 = new JTextField(p.getDato2());
        JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
        form.add(new JLabel("Nombres:"));
        form.add(txtN);
        form.add(new JLabel(etiqueta1(p.getTipo())));
        form.add(txtD1);
        form.add(new JLabel(etiqueta2(p.getTipo())));
        form.add(txtD2);

        int op = JOptionPane.showConfirmDialog(this, form, "Editar a " + p.getNroDoc(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) return;
        try {
            usuarios.editarPersona(p, txtN.getText(), txtD1.getText(), txtD2.getText());
            ventana.refrescarTodo();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo editar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cambiarEstado(Persona p) {
        try {
            usuarios.cambiarEstado(p);
            ventana.refrescarTodo();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo cambiar", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void eliminar(Persona p) {
        int op = JOptionPane.showConfirmDialog(this,
                "Eliminar a " + p.getNombres() + " (DNI " + p.getNroDoc() + ") y su cuenta?\n"
                + "Sus pagos anteriores se conservan. Esta accion no se puede deshacer.",
                "Eliminar cuenta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op != JOptionPane.YES_OPTION) return;
        try {
            gestor.eliminarPersona(p);
            ventana.refrescarTodo();
            JOptionPane.showMessageDialog(this, "Cuenta eliminada: " + p.getNombres() + ".");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo eliminar", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Una fila por persona: franja verde si esta activa o gris si no, sus datos y los botones.
    private JPanel crearFila(Persona p) {
        boolean activa = p.getUsuario() == null || p.getUsuario().isActivo();
        JPanel fila = new JPanel(new BorderLayout(12, 0));
        fila.setBackground(Color.WHITE);

        JPanel franja = new JPanel(new GridLayout(1, 1));
        franja.setBackground(activa ? Estilo.VERDE : Estilo.GRIS);
        franja.add(new JLabel("      "));
        fila.add(franja, BorderLayout.WEST);

        JLabel linea1 = Estilo.negrita(p.getNombres() + "  |  " + p.getTipo() + "  |  DNI " + p.getNroDoc()
                + "  |  Descuento " + Math.round(p.getDescuento() * 100) + "%");
        JLabel linea2 = Estilo.detalle(etiqueta1(p.getTipo()) + " " + p.getDato1()
                + "  |  " + etiqueta2(p.getTipo()) + " " + p.getDato2()
                + "  |  Rol: " + (p.getUsuario() == null ? "-" : p.getUsuario().getRol().getNombre())
                + "  |  Deuda: S/ " + String.format("%.2f", gestor.verDeuda(p))
                + "  |  " + (activa ? "ACTIVO" : "INACTIVO"));
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 4));
        textos.setBackground(Color.WHITE);
        textos.add(linea1);
        textos.add(linea2);
        fila.add(textos, BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 12));
        botones.setBackground(Color.WHITE);
        if (usuarios.getRolSesion().puedeRegistrarPersona()) {
            JButton btnEditar = Estilo.boton("Editar");
            JButton btnEstado = Estilo.botonSuave(activa ? "Desactivar" : "Activar");
            btnEditar.addActionListener(new AccionFila(p, "editar"));
            JButton btnEliminar = Estilo.boton("Eliminar");
            btnEstado.addActionListener(new AccionFila(p, "estado"));
            btnEliminar.addActionListener(new AccionFila(p, "eliminar"));
            botones.add(btnEditar);
            botones.add(btnEstado);
            botones.add(btnEliminar);
        }
        fila.add(botones, BorderLayout.EAST);
        return fila;
    }

    // Recarga la lista (con lo escrito en el buscador) y habilita el formulario segun el rol.
    public void refrescar() {
        listaFilas.removeAll();
        for (Persona p : usuarios.buscar(txtBuscar.getText(), (String) cboOrden.getSelectedItem())) {
            listaFilas.add(crearFila(p));
        }
        listaFilas.revalidate();
        listaFilas.repaint();

        boolean puede = usuarios.getRolSesion().puedeRegistrarPersona();
        btnRegistrar.setEnabled(puede);
        for (Component c : formulario.getComponents()) c.setEnabled(puede);
    }

    private class AccionBuscar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            refrescar();
        }
    }

    private class AccionLimpiar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            txtBuscar.setText("");
            refrescar();
        }
    }

    private class AccionCambiarTipo implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            cambiarEtiquetas();
        }
    }

    private class AccionRegistrar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            registrarPersona();
        }
    }

    private class AccionFila implements ActionListener {
        private final Persona persona;
        private final String accion;

        AccionFila(Persona persona, String accion) {
            this.persona = persona;
            this.accion = accion;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            if (accion.equals("editar")) {
                editar(persona);
            } else if (accion.equals("estado")) {
                cambiarEstado(persona);
            } else if (accion.equals("eliminar")) {
                eliminar(persona);
            }
        }
    }
}
