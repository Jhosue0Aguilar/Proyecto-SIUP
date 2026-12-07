import java.util.ArrayList;

// Interfaz propia: todo documento que se puede guardar como archivo de texto o como pagina HTML.
// Solo trae constantes (public static final) y declaraciones de metodo (public abstract).
public interface Exportable {
    String EXT_TEXTO = ".txt";
    String EXT_HTML = ".html";

    // Nombre base del documento (sin extension), por ejemplo C-0001.
    String getCodigo();

    // Filas del archivo de texto plano.
    ArrayList<String> formatoFilas();

    // Lineas de la pagina HTML.
    ArrayList<String> formatoHtml();
}
