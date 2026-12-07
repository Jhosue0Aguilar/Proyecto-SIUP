import javax.swing.JOptionPane;

public class Main {
    public static void main(String[] args) {
        RepositorioArchivos repositorio = new RepositorioArchivos("personas.dat", "pagos.dat");
        repositorio.guardarEstadoAnterior();
        GestorUsuarios usuarios = new GestorUsuarios(repositorio);
        GestorPagos gestor = new GestorPagos(repositorio, usuarios);
        if (!repositorio.getAvisos().isEmpty()) {
            String texto = "";
            for (String aviso : repositorio.getAvisos()) texto += aviso + "\n";
            JOptionPane.showMessageDialog(null, texto, "Verificacion de archivos",
                    JOptionPane.WARNING_MESSAGE);
        }
        new VentanaLogin(usuarios, gestor).setVisible(true);
    }
}
