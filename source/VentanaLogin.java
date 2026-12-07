import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class VentanaLogin extends JFrame {
    private static final int MAX_INTENTOS = 3;

    private JTextField txtUsuario = new JTextField(18);
    private JTextField txtClave = new JTextField(18);
    private JButton btnIngresar = Estilo.boton("Ingresar");
    private JButton btnRegistrar = Estilo.botonSuave("Crear cuenta nueva");
    private GestorUsuarios usuarios;
    private GestorPagos gestor;

    private int intentos = 0;

    public VentanaLogin(GestorUsuarios usuarios, GestorPagos gestor) {
        this.usuarios = usuarios;
        this.gestor = gestor;
        setTitle("Sistema de Pagos - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(400, 500);

        // Cabecera guinda con el titulo.
        JPanel titulos = new JPanel(new GridLayout(2, 1, 0, 6));
        titulos.setBackground(Estilo.GUINDA);
        titulos.add(Estilo.titulo("SISTEMA DE PAGOS", 24, Color.WHITE));
        JLabel subtitulo = new JLabel("Inicia sesion para continuar", SwingConstants.CENTER);
        subtitulo.setForeground(Estilo.ROSA);
        titulos.add(subtitulo);
        JPanel cabecera = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 28));
        cabecera.setBackground(Estilo.GUINDA);
        cabecera.add(titulos);

        // Formulario: etiqueta encima de cada campo.
        Estilo.campo(txtUsuario);
        Estilo.campo(txtClave);
        JPanel campos = new JPanel(new GridLayout(7, 1, 0, 6));
        campos.setBackground(Color.WHITE);
        campos.add(Estilo.negrita("Usuario"));
        campos.add(txtUsuario);
        campos.add(Estilo.negrita("Clave"));
        campos.add(txtClave);
        campos.add(new JLabel(" "));
        campos.add(btnIngresar);
        campos.add(btnRegistrar);
        JPanel formulario = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 24));
        formulario.setBackground(Color.WHITE);
        formulario.add(campos);

        btnIngresar.addActionListener(new AccionIngresar());
        btnRegistrar.addActionListener(new AccionRegistrar());
        txtUsuario.addActionListener(new AccionIngresar());
        txtClave.addActionListener(new AccionIngresar());

        // Aviso al pie de la ventana.
        JPanel pie = new JPanel(new GridLayout(2, 1, 0, 2));
        pie.setBackground(Estilo.FONDO);
        JLabel aviso1 = Estilo.detalle("Sistema de uso institucional autorizado.");
        JLabel aviso2 = Estilo.detalle("Protege la confidencialidad de los datos academicos y financieros.");
        aviso1.setHorizontalAlignment(SwingConstants.CENTER);
        aviso2.setHorizontalAlignment(SwingConstants.CENTER);
        pie.add(aviso1);
        pie.add(aviso2);
        JPanel pieCentrado = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        pieCentrado.setBackground(Estilo.FONDO);
        pieCentrado.add(pie);

        setLayout(new BorderLayout());
        add(cabecera, BorderLayout.NORTH);
        add(formulario, BorderLayout.CENTER);
        add(pieCentrado, BorderLayout.SOUTH);
    }

    private void ingresar() {
        String u = txtUsuario.getText().trim();
        String c = txtClave.getText();
        if (!usuarios.iniciarSesion(u, c)) {
            intentos++;
            txtClave.setText("");
            if (intentos >= MAX_INTENTOS) {
                JOptionPane.showMessageDialog(this,
                        "Se alcanzaron " + MAX_INTENTOS + " intentos fallidos. Se cerrara el acceso.",
                        "Acceso bloqueado", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
            JOptionPane.showMessageDialog(this,
                    "Credenciales incorrectas o usuario inactivo. Intento " + intentos + " de " + MAX_INTENTOS + ".",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        intentos = 0;
        new VentanaPrincipal(usuarios, gestor).setVisible(true);
        setVisible(false);
    }

    // Abre el formulario de registro; si se crea la cuenta, deja el usuario listo para ingresar.
    private void registrar() {
        Persona nueva = FormularioRegistro.mostrar(this, usuarios);
        if (nueva != null) {
            txtUsuario.setText(nueva.getUsuario().getUsuario());
            txtClave.setText("");
            txtClave.requestFocus();
        }
    }

    private class AccionRegistrar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            registrar();
        }
    }

    private class AccionIngresar implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            ingresar();
        }
    }
}
