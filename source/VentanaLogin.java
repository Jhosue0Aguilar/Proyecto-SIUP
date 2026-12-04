import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

public class VentanaLogin extends JFrame {
    private static final Color AZUL = new Color(25, 83, 160);
    private static final Color AZUL_HOVER = new Color(18, 62, 122);

    private JTextField txtUsuario = new JTextField(18);
    private JPasswordField txtClave = new JPasswordField(18);
    private GestorPagos gestor;

    public VentanaLogin(GestorPagos gestor) {
        this.gestor = gestor;
        setTitle("Sistema de Pagos - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Cabecera con color para dar identidad a la ventana.
        JPanel cabecera = new JPanel(new GridLayout(2, 1, 0, 4));
        cabecera.setBackground(AZUL);
        cabecera.setBorder(BorderFactory.createEmptyBorder(22, 20, 22, 20));
        JLabel titulo = new JLabel("SISTEMA DE PAGOS", SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Inicia sesion para continuar", SwingConstants.CENTER);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(200, 220, 245));
        cabecera.add(titulo);
        cabecera.add(subtitulo);

        estilizarCampo(txtUsuario);
        estilizarCampo(txtClave);

        JButton btnIngresar = new JButton("Ingresar");
        estilizarBoton(btnIngresar);
        btnIngresar.addActionListener(e -> ingresar());
        txtClave.addActionListener(e -> ingresar());

        // Formulario con las etiquetas encima de cada campo.
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(22, 30, 26, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridy = 0;
        form.add(crearEtiqueta("Usuario"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(4, 0, 14, 0);
        form.add(txtUsuario, gbc);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(crearEtiqueta("Clave"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 22, 0);
        form.add(txtClave, gbc);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 0, 0);
        form.add(btnIngresar, gbc);

        setLayout(new BorderLayout());
        add(cabecera, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        getRootPane().setDefaultButton(btnIngresar);
        pack();
        setLocationRelativeTo(null);
    }

    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(60, 60, 60));
        return lbl;
    }

    private void estilizarCampo(JTextField campo) {
        campo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 190, 190)),
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
    }

    // Se desactiva el relleno nativo para que Windows respete el color de fondo del boton.
    private void estilizarBoton(JButton boton) {
        boton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        boton.setForeground(Color.WHITE);
        boton.setBackground(AZUL);
        boton.setOpaque(true);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(false);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setPreferredSize(new Dimension(100, 40));
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { boton.setBackground(AZUL_HOVER); }
            @Override
            public void mouseExited(MouseEvent e) { boton.setBackground(AZUL); }
        });
    }

    private void ingresar() {
        String u = txtUsuario.getText().trim();
        String c = new String(txtClave.getPassword());
        if (!gestor.iniciarSesion(u, c)) {
            JOptionPane.showMessageDialog(this, "Credenciales incorrectas o usuario inactivo.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            txtClave.setText("");
            return;
        }
        new VentanaPrincipal(gestor).setVisible(true);
        dispose();
    }
}