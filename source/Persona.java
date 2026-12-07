import java.io.Serializable;

public abstract class Persona implements Serializable {
    private static final long serialVersionUID = 7262444513805506870L;

    public static final String[] TIPOS = {"Estudiante", "Docente", "Externo"};

    private final int id;
    private String nombres;
    private final String nroDoc;
    private Usuario usuario;

    // protected: solo las subclases (Estudiante, Docente, Externo) llaman a este constructor.
    protected Persona(int id, String nombres, String nroDoc) {
        this.id = id;
        this.nombres = nombres;
        this.nroDoc = nroDoc;
    }

    // Crea el tipo de persona indicado ("Estudiante", "Docente" o "Externo").
    public static Persona crear(String tipo, int id, String nombres, String nroDoc, String dato1, String dato2) {
        if ("Estudiante".equals(tipo)) return new Estudiante(id, nombres, nroDoc, dato1, dato2);
        if ("Docente".equals(tipo)) return new Docente(id, nombres, nroDoc, dato1, dato2);
        if ("Externo".equals(tipo)) return new Externo(id, nombres, nroDoc, dato1, dato2);
        throw new IllegalArgumentException("Tipo de persona no valido.");
    }

    // Descuento como fraccion entre 0 y 1 (0.10 = 10 %). Por defecto no hay descuento.
    public double getDescuento() {
        return 0.0;
    }

    public abstract String getTipo();

    // Los dos datos propios de cada tipo (codigo/carrera, codigo/departamento, empresa/RUC).
    public abstract String getDato1();
    public abstract String getDato2();
    public abstract void setDatos(String dato1, String dato2);

    public int getId() {
        return id;
    }
    public String getNombres() {
        return nombres;
    }
    public void setNombres(String nombres) {
        this.nombres = nombres;
    }
    public String getNroDoc() {
        return nroDoc;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    // protected: las subclases lo usan en su toString para agregar sus dos datos propios.
    protected String formatoDatos(String etiqueta1, String etiqueta2) {
        return " | " + etiqueta1 + ": " + getDato1() + " | " + etiqueta2 + ": " + getDato2();
    }

    // Dos personas son la misma si tienen el mismo nro. de documento.
    @Override
    public boolean equals(Object otro) {
        if (this == otro) return true;
        if (!(otro instanceof Persona)) return false;
        Persona p = (Persona) otro;
        return nroDoc.equals(p.nroDoc);
    }

    @Override
    public int hashCode() {
        return nroDoc.hashCode();
    }

    @Override
    public String toString() {
        return "[" + id + "] " + getTipo() + " - " + nombres + " (Doc: " + nroDoc + ")";
    }
}
