import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

// Formulario emergente para que una persona nueva cree su cuenta desde la pantalla de login.
// Usa solo JOptionPane y los componentes del Tema 6. La cuenta se crea siempre con rol Usuario.
public class FormularioRegistro {
    private FormularioRegistro() {
    }

    // Muestra el formulario hasta que el registro sea correcto o la persona cancele.
    // Devuelve la persona registrada, o null si cancelo.
    public static Persona mostrar(Component padre, GestorUsuarios usuarios) {
        final JComboBox<String> cboTipo = new JComboBox<>(Persona.TIPOS);
        JTextField txtNombres = new JTextField(18);
        JTextField txtDoc = new JTextField();
        final JLabel lblDato1 = new JLabel("Codigo:");
        final JLabel lblDato2 = new JLabel("Carrera:");
        JTextField txtDato1 = new JTextField();
        JTextField txtDato2 = new JTextField();
        JTextField txtClave = new JTextField();
        JTextField txtClave2 = new JTextField();

        // Cambia las etiquetas de los dos datos propios segun el tipo elegido.
        cboTipo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String tipo = (String) cboTipo.getSelectedItem();
                lblDato1.setText("Externo".equals(tipo) ? "Empresa:" : "Codigo:");
                if ("Estudiante".equals(tipo)) lblDato2.setText("Carrera:");
                else if ("Docente".equals(tipo)) lblDato2.setText("Departamento:");
                else lblDato2.setText("RUC (11 digitos):");
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Tipo:"));
        form.add(cboTipo);
        form.add(new JLabel("Nombres:"));
        form.add(txtNombres);
        form.add(new JLabel("Nro. documento (8 digitos):"));
        form.add(txtDoc);
        form.add(lblDato1);
        form.add(txtDato1);
        form.add(lblDato2);
        form.add(txtDato2);
        form.add(new JLabel("Clave:"));
        form.add(txtClave);
        form.add(new JLabel("Repite la clave:"));
        form.add(txtClave2);

        while (true) {
            int op = JOptionPane.showConfirmDialog(padre, form, "Crear cuenta nueva",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (op != JOptionPane.OK_OPTION) return null;

            if (!txtClave.getText().equals(txtClave2.getText())) {
                JOptionPane.showMessageDialog(padre, "Las dos claves no coinciden.",
                        "No se pudo registrar", JOptionPane.WARNING_MESSAGE);
                continue;
            }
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
                JOptionPane.showMessageDialog(padre, ex.getMessage(),
                        "No se pudo registrar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
