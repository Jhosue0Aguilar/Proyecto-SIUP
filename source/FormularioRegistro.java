import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

// Ventana emergente para que una persona nueva cree su cuenta desde la pantalla de login.
// Tiene el mismo aspecto que el login (cabecera guinda, formulario blanco y pie rosa) y usa solo
// JOptionPane y los componentes del Tema 6. La cuenta se crea siempre con rol Usuario.
public class FormularioRegistro {
    private static final int CREAR = 1;

    private JComboBox<String> cboTipo = new JComboBox<>(Persona.TIPOS);
    private JTextField txtNombres = new JTextField(16);
    private JTextField txtDoc = new JTextField(16);
    private JLabel lblDato1 = Estilo.negrita("Codigo");
    private JLabel lblDato2 = Estilo.negrita("Carrera");
    private JTextField txtDato1 = new JTextField(16);
    private JTextField txtDato2 = new JTextField(16);
    private JTextField txtClave = new JTextField(16);
    private JTextField txtClave2 = new JTextField(16);
    private JPanel panel;

    private FormularioRegistro() {
        Estilo.campo(txtNombres);
        Estilo.campo(txtDoc);
        Estilo.campo(txtDato1);
        Estilo.campo(txtDato2);
        Estilo.campo(txtClave);
        Estilo.campo(txtClave2);
        cboTipo.addActionListener(new AccionCambiarTipo());

        // Cabecera guinda con el titulo, igual que la del login.
        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 6));
        titulos.setBackground(Estilo.GUINDA);
        titulos.add(Estilo.titulo("CREAR CUENTA", 22, Color.WHITE));
        JLabel subtitulo = new JLabel("Completa tus datos para registrarte", SwingConstants.CENTER);
        subtitulo.setForeground(Estilo.ROSA);
        titulos.add(subtitulo);
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
        cabecera.setBackground(Estilo.GUINDA);
        cabecera.add(titulos);

        // Formulario: etiqueta y campo en cada fila.
        JPanel campos = new JPanel(new GridLayout(7, 2, 10, 10));
        campos.setBackground(Color.WHITE);
        campos.add(Estilo.negrita("Tipo"));
        campos.add(cboTipo);
        campos.add(Estilo.negrita("Nombres"));
        campos.add(txtNombres);
        campos.add(Estilo.negrita("Nro. documento (8 digitos)"));
        campos.add(txtDoc);
        campos.add(lblDato1);
        campos.add(txtDato1);
        campos.add(lblDato2);
        campos.add(txtDato2);
        campos.add(Estilo.negrita("Clave"));
        campos.add(txtClave);
        campos.add(Estilo.negrita("Repite la clave"));
        campos.add(txtClave2);
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 20));
        formulario.setBackground(Color.WHITE);
        formulario.add(campos);

        // Pie rosa con los avisos.
        JPanel pie = new JPanel(new GridLayout(2, 1, 0, 2));
        pie.setBackground(Estilo.FONDO);
        JLabel aviso1 = Estilo.detalle("Tu usuario sera tu nro. de documento.");
        JLabel aviso2 = Estilo.detalle("La cuenta se crea con rol Usuario.");
        aviso1.setHorizontalAlignment(SwingConstants.CENTER);
        aviso2.setHorizontalAlignment(SwingConstants.CENTER);
        pie.add(aviso1);
        pie.add(aviso2);
        JPanel pieCentrado = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pieCentrado.setBackground(Estilo.FONDO);
        pieCentrado.add(pie);

        panel = new JPanel(new BorderLayout());
        panel.setBackground(Estilo.FONDO);
        panel.add(cabecera, BorderLayout.NORTH);
        panel.add(formulario, BorderLayout.CENTER);
        panel.add(pieCentrado, BorderLayout.SOUTH);
    }

    // Muestra la ventana hasta que el registro sea correcto o la persona cancele.
    // Devuelve la persona registrada, o null si cancelo.
    public static Persona mostrar(Component padre, GestorUsuarios usuarios) {
        return new FormularioRegistro().pedir(padre, usuarios);
    }

    private Persona pedir(Component padre, GestorUsuarios usuarios) {
        // Los colores de la ventana emergente (fondo y zona de botones) se cambian solo mientras esta abierta.
        Object fondoPanel = UIManager.get("Panel.background");
        Object fondoOpcion = UIManager.get("OptionPane.background");
        UIManager.put("Panel.background", Estilo.FONDO);
        UIManager.put("OptionPane.background", Estilo.FONDO);
        try {
            while (true) {
                if (pedirDatos(padre) != CREAR) return null;
                if (hayErrores(padre)) continue;
                try {
                    Persona p = usuarios.registrarUsuarioNuevo((String) cboTipo.getSelectedItem(),
                            txtNombres.getText(), txtDoc.getText(), txtDato1.getText(), txtDato2.getText(),
                            txtClave.getText());
                    JOptionPane.showMessageDialog(padre,
                            "Cuenta creada para " + p.getNombres() + ".\n\n"
                            + "Usuario: " + p.getUsuario().getUsuario() + " (tu nro. de documento)\n"
                            + "Rol: " + p.getUsuario().getRol().getNombre() + "\n\n"
                            + "Ya puedes iniciar sesion.",
                            "Cuenta creada", JOptionPane.INFORMATION_MESSAGE);
                    return p;
                } catch (IllegalArgumentException ex) {
                    pintar(txtDoc, ex.getMessage().contains("documento"));
                    JOptionPane.showMessageDialog(padre, ex.getMessage(),
                            "No se pudo registrar", JOptionPane.WARNING_MESSAGE);
                }
            }
        } finally {
            UIManager.put("Panel.background", fondoPanel);
            UIManager.put("OptionPane.background", fondoOpcion);
        }
    }

    // Abre la ventana con los dos botones del programa (guinda y rosa). Devuelve CREAR o 0 si cancela.
    private int pedirDatos(Component padre) {
        final JOptionPane opcion = new JOptionPane(panel, JOptionPane.PLAIN_MESSAGE);
        JButton btnCrear = Estilo.boton("Crear cuenta");
        JButton btnCancelar = Estilo.botonSuave("Cancelar");
        btnCrear.addActionListener(new AccionElegir(opcion, CREAR));
        btnCancelar.addActionListener(new AccionElegir(opcion, 0));
        opcion.setOptions(new Object[] {btnCrear, btnCancelar});
        opcion.setInitialValue(btnCrear);
        opcion.setBackground(Estilo.FONDO);
        JDialog ventana = opcion.createDialog(padre, "Crear cuenta nueva");
        ventana.setVisible(true);
        ventana.dispose();
        Object valor = opcion.getValue();
        return valor instanceof Integer ? (Integer) valor : 0;
    }

    // Marca en rojo los campos con error y avisa. Devuelve true si hay alguno.
    private boolean hayErrores(Component padre) {
        String tipo = (String) cboTipo.getSelectedItem();
        boolean malNombres = txtNombres.getText().trim().isEmpty();
        boolean malDoc = !ValidadorFormatos.validarDocumento(txtDoc.getText().trim());
        boolean malDato1 = txtDato1.getText().trim().isEmpty();
        boolean malDato2 = txtDato2.getText().trim().isEmpty()
                || ("Externo".equals(tipo) && !ValidadorFormatos.validarRuc(txtDato2.getText().trim()));
        boolean malClave = txtClave.getText().isEmpty();
        boolean malClave2 = !txtClave.getText().equals(txtClave2.getText());
        pintar(txtNombres, malNombres);
        pintar(txtDoc, malDoc);
        pintar(txtDato1, malDato1);
        pintar(txtDato2, malDato2);
        pintar(txtClave, malClave);
        pintar(txtClave2, malClave2);
        if (malNombres || malDoc || malDato1 || malDato2 || malClave || malClave2) {
            String texto = "Revisa los campos marcados en rojo.\nEl documento debe tener 8 digitos y el RUC 11.";
            if (malClave2 && !malClave) texto = "Las dos claves no coinciden.";
            JOptionPane.showMessageDialog(padre, texto, "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return true;
        }
        return false;
    }

    // Los campos con error se pintan de rojo pastel.
    private void pintar(JTextField campo, boolean error) {
        campo.setBackground(error ? Estilo.ERROR : Color.WHITE);
    }

    // Cambia el nombre de los dos ultimos campos segun el tipo de persona.
    private class AccionCambiarTipo implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String tipo = (String) cboTipo.getSelectedItem();
            lblDato1.setText("Externo".equals(tipo) ? "Empresa" : "Codigo");
            if ("Estudiante".equals(tipo)) lblDato2.setText("Carrera");
            else if ("Docente".equals(tipo)) lblDato2.setText("Departamento");
            else lblDato2.setText("RUC (11 digitos)");
        }
    }

    // Al pulsar un boton se guarda la eleccion en el JOptionPane, y eso cierra la ventana.
    private static class AccionElegir implements ActionListener {
        private final JOptionPane opcion;
        private final int valor;

        AccionElegir(JOptionPane opcion, int valor) {
            this.opcion = opcion;
            this.valor = valor;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            opcion.setValue(Integer.valueOf(valor));
        }
    }
}
