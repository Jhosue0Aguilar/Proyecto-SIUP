import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class PanelPersonas extends JPanel {
    private GestorPagos gestor;
    private DefaultTableModel modeloTabla;

    private JPanel formulario = new JPanel(new GridLayout(5, 2, 6, 6));
    private JComboBox<String> cboTipo = new JComboBox<>(Persona.TIPOS);
    private JTextField txtNombres = new JTextField();
    private JTextField txtDoc = new JTextField();
    private JLabel lblDato1 = new JLabel("Codigo:");
    private JLabel lblDato2 = new JLabel("Carrera:");
    private JTextField txtDato1 = new JTextField();
    private JTextField txtDato2 = new JTextField();
    private JButton btnRegistrar = new JButton("Registrar persona");

    public PanelPersonas(GestorPagos gestor) {
        this.gestor = gestor;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        modeloTabla = new DefaultTableModel(new String[]{"ID", "Tipo", "Nombres", "Deuda (S/)"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        add(new JScrollPane(new JTable(modeloTabla)), BorderLayout.CENTER);

        formulario.setBorder(BorderFactory.createTitledBorder("Nueva persona"));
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

        cboTipo.addActionListener(e -> cambiarEtiquetas());
        btnRegistrar.addActionListener(e -> registrarPersona());

        JPanel sur = new JPanel(new BorderLayout(6, 6));
        sur.add(formulario, BorderLayout.CENTER);
        sur.add(btnRegistrar, BorderLayout.SOUTH);
        add(sur, BorderLayout.SOUTH);

        refrescar();
    }

    // Cambia el nombre de los dos ultimos campos segun el tipo de persona.
    private void cambiarEtiquetas() {
        String tipo = (String) cboTipo.getSelectedItem();
        if ("Estudiante".equals(tipo)) {
            lblDato1.setText("Codigo:");
            lblDato2.setText("Carrera:");
        } else if ("Docente".equals(tipo)) {
            lblDato1.setText("Codigo:");
            lblDato2.setText("Departamento:");
        } else {
            lblDato1.setText("Empresa:");
            lblDato2.setText("RUC (11 digitos):");
        }
    }

    public void registrarPersona() {
        String tipo = (String) cboTipo.getSelectedItem();
        try {
            Persona p = gestor.registrarPersona(tipo, txtNombres.getText(), txtDoc.getText(),
                    txtDato1.getText(), txtDato2.getText());
            JOptionPane.showMessageDialog(this,
                    "Persona registrada: " + p.getTipo() + " - " + p.getNombres() + "\n\n"
                    + "Usuario: " + p.getUsuario().getUsuario() + "\n"
                    + "Clave inicial: " + p.getUsuario().getClaveHash() + " (su nro. de documento)",
                    "Persona registrada", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.WARNING_MESSAGE);
            return;
        }

        txtNombres.setText("");
        txtDoc.setText("");
        txtDato1.setText("");
        txtDato2.setText("");
        refrescar();
    }

    // Recarga la tabla y habilita el formulario solo si el rol tiene el permiso REGISTRAR_PERSONA.
    public void refrescar() {
        modeloTabla.setRowCount(0);
        for (Persona p : gestor.getPersonas()) {
            modeloTabla.addRow(new Object[]{
                    p.getId(), p.getTipo(), p.getNombres(), String.format("%.2f", p.verDeuda())});
        }
        boolean puede = gestor.tienePermiso(Permiso.REGISTRAR_PERSONA);
        btnRegistrar.setEnabled(puede);
        for (Component c : formulario.getComponents()) c.setEnabled(puede);
    }
}
