import java.awt.*;
import javax.swing.*;

// Clase de utilidad (como ValidadorFormatos): colores guinda y metodos para crear
// botones y etiquetas con el mismo aspecto en todas las ventanas.
public class Estilo {
    public static final Color GUINDA = new Color(128, 24, 52);
    public static final Color GUINDA_OSCURO = new Color(92, 14, 36);
    public static final Color ROSA = new Color(240, 214, 221);
    public static final Color FONDO = new Color(249, 241, 243);
    public static final Color TEXTO = new Color(60, 40, 46);
    public static final Color GRIS_TEXTO = new Color(120, 100, 106);

    // Colores de estado (suaves, para que no compitan con el guinda).
    public static final Color ERROR = new Color(255, 205, 210);
    public static final Color VERDE = new Color(198, 239, 206);
    public static final Color AMBAR = new Color(255, 236, 179);
    public static final Color CORAL = new Color(255, 204, 188);
    public static final Color CELESTE = new Color(187, 222, 251);
    public static final Color GRIS = new Color(224, 224, 224);

    private Estilo() {
    }

    // Boton principal: fondo guinda y letra blanca.
    public static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(GUINDA);
        b.setForeground(Color.WHITE);
        return b;
    }

    // Boton secundario: fondo rosa claro y letra guinda.
    public static JButton botonSuave(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(ROSA);
        b.setForeground(GUINDA_OSCURO);
        return b;
    }

    // Etiqueta grande (titulos y cifras).
    public static JLabel titulo(String texto, int tamano, Color color) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(new Font("SansSerif", Font.BOLD, tamano));
        l.setForeground(color);
        return l;
    }

    // Etiqueta en negrita con el color de texto normal.
    public static JLabel negrita(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(TEXTO);
        return l;
    }

    // Etiqueta con letra normal (los JLabel salen en negrita por defecto).
    public static JLabel normal(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(TEXTO);
        return l;
    }

    // Etiqueta pequena y gris para datos secundarios.
    public static JLabel detalle(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("SansSerif", Font.PLAIN, 12));
        l.setForeground(GRIS_TEXTO);
        return l;
    }

    // Letra mas grande para los campos de texto.
    public static void campo(JTextField campo) {
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
    }

    // Deja un espacio a izquierda y derecha del componente (sin usar bordes).
    public static JPanel margen(Component contenido) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(FONDO);
        p.add(new JLabel("    "), BorderLayout.WEST);
        p.add(new JLabel("    "), BorderLayout.EAST);
        p.add(new JLabel(" "), BorderLayout.SOUTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }
}
