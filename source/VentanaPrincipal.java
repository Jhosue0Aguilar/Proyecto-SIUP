import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

public class VentanaPrincipal extends JFrame {
    private GestorUsuarios usuarios;
    private GestorPagos gestor;
    private PanelPagos panelPagos;
    private PanelPersonas panelPersonas;
    private JPanel contenido = new JPanel(new BorderLayout());
    private JButton btnPagos = new JButton("Pagos");
    private JButton btnPersonas = new JButton("Personas");

    public VentanaPrincipal(GestorUsuarios usuarios, GestorPagos gestor) {
        this.usuarios = usuarios;
        this.gestor = gestor;
        Persona sesion = usuarios.getPersonaSesion();
        setTitle("Sistema de Pagos - " + sesion.getNombres()
                + " (" + sesion.getUsuario().getRol().getNombre() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1050, 700);

        panelPagos = new PanelPagos(usuarios, gestor, this);
        panelPersonas = new PanelPersonas(usuarios, gestor, this);

        // Franja guinda de arriba: titulo y nombre a la izquierda, botones a la derecha.
        JLabel titulo = Estilo.titulo("SISTEMA DE PAGOS", 18, Color.WHITE);
        JLabel quien = new JLabel(sesion.getNombres() + "  -  " + sesion.getUsuario().getRol().getNombre());
        quien.setForeground(Estilo.ROSA);
        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 14));
        izquierda.setBackground(Estilo.GUINDA);
        izquierda.add(titulo);
        izquierda.add(quien);

        JButton btnRespaldo = Estilo.botonSuave("Respaldo anterior");
        JButton btnClave = Estilo.botonSuave("Cambiar clave");
        JButton btnSalir = Estilo.botonSuave("Cerrar sesion");
        btnRespaldo.addActionListener(new AccionRespaldo());
        btnClave.addActionListener(new AccionCambiarClave());
        btnSalir.addActionListener(new AccionSalir());
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        derecha.setBackground(Estilo.GUINDA);
        // El respaldo manual solo aparece para el rol que tiene ese permiso.
        if (usuarios.getRolSesion().puedeRespaldar()) derecha.add(btnRespaldo);
        derecha.add(btnClave);
        derecha.add(btnSalir);

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setBackground(Estilo.GUINDA);
        cabecera.add(izquierda, BorderLayout.WEST);
        cabecera.add(derecha, BorderLayout.EAST);

        // Barra oscura con los botones que cambian de seccion.
        btnPagos.addActionListener(new AccionMostrarPagos());
        btnPersonas.addActionListener(new AccionMostrarPersonas());
        JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        navegacion.setBackground(Estilo.GUINDA_OSCURO);
        navegacion.add(btnPagos);
        navegacion.add(btnPersonas);

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(cabecera, BorderLayout.NORTH);
        norte.add(navegacion, BorderLayout.CENTER);

        contenido.setBackground(Estilo.FONDO);
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(Estilo.FONDO);
        add(norte, BorderLayout.NORTH);
        add(contenido, BorderLayout.CENTER);

        aplicarPermisos();
        mostrarPagos();
    }

    // Cambia la seccion visible y resalta el boton de la seccion activa.
    private void mostrar(JPanel panel, JButton activo, JButton otro) {
        contenido.removeAll();
        contenido.add(Estilo.margen(panel), BorderLayout.CENTER);
        contenido.validate();
        contenido.repaint();
        activo.setBackground(Color.WHITE);
        activo.setForeground(Estilo.GUINDA);
        otro.setBackground(Estilo.GUINDA);
        otro.setForeground(Color.WHITE);
    }

    private void mostrarPagos() {
        mostrar(panelPagos, btnPagos, btnPersonas);
    }

    private void mostrarPersonas() {
        mostrar(panelPersonas, btnPersonas, btnPagos);
    }

    // Actualiza las dos secciones despues de un cambio (lo de una afecta a la otra).
    public void refrescarTodo() {
        aplicarPermisos();
    }

    // Cada panel habilita o deshabilita sus botones segun los permisos del rol al refrescarse.
    private void aplicarPermisos() {
        panelPagos.refrescar();
        panelPersonas.refrescar();
    }

    public void cerrarSesion() {
        usuarios.cerrarSesion();
        new VentanaLogin(usuarios, gestor).setVisible(true);
        setVisible(false);
    }

    private class AccionMostrarPagos implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            mostrarPagos();
        }
    }

    private class AccionMostrarPersonas implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            mostrarPersonas();
        }
    }

    private class AccionSalir implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            cerrarSesion();
        }
    }

    private class AccionRespaldo implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            try {
                if (gestor.respaldarEjecucionAnterior()) {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "Respaldo de la ejecucion anterior guardado en:\n"
                            + "respaldo_manual_personas.dat\nrespaldo_manual_pagos.dat",
                            "Respaldo manual", JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(VentanaPrincipal.this,
                            "Aun no hay datos de una ejecucion anterior para respaldar.",
                            "Respaldo manual", JOptionPane.WARNING_MESSAGE);
                }
            } catch (IllegalStateException ex) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, ex.getMessage(),
                        "No se pudo respaldar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private class AccionCambiarClave implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            JTextField txtActual = new JTextField(12);
            JTextField txtNueva = new JTextField(12);
            JTextField txtRepetir = new JTextField(12);
            JPanel form = new JPanel(new GridLayout(3, 2, 6, 6));
            form.add(new JLabel("Clave actual:"));
            form.add(txtActual);
            form.add(new JLabel("Clave nueva:"));
            form.add(txtNueva);
            form.add(new JLabel("Repetir clave nueva:"));
            form.add(txtRepetir);

            int op = JOptionPane.showConfirmDialog(VentanaPrincipal.this, form, "Cambiar clave",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (op != JOptionPane.OK_OPTION) return;

            String nueva = txtNueva.getText();
            if (!nueva.equals(txtRepetir.getText())) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Las claves nuevas no coinciden.",
                        "No se pudo cambiar", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                usuarios.cambiarClave(txtActual.getText(), nueva);
                JOptionPane.showMessageDialog(VentanaPrincipal.this, "Clave actualizada.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(VentanaPrincipal.this, ex.getMessage(),
                        "No se pudo cambiar", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
