import java.util.*;

public abstract class Persona {
    public static final String[] TIPOS = {"Estudiante", "Docente", "Externo"};

    private final int id;
    private final String nombres;
    private final String nroDoc;
    private Usuario usuario;
    private final List<Pago> pagos = new ArrayList<>();

    public Persona(int id, String nombres, String nroDoc) {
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

    // Suma los pagos que todavia no se han cobrado (pendientes y rechazados).
    public double verDeuda() {
        double deuda = 0;
        for (Pago p : pagos) {
            if (p.getEstado() == EstadoPago.PENDIENTE || p.getEstado() == EstadoPago.RECHAZADO) {
                deuda += p.getMonto();
            }
        }
        return deuda;
    }

    // Descuento como fraccion entre 0 y 1 (0.10 = 10 %). Por defecto no hay descuento.
    public double getDescuento() {
        return 0.0;
    }

    public abstract String getTipo();

    public void agregarPago(Pago p) {
        pagos.add(p);
    }

    public int getId() {
        return id;
    }
    public String getNombres() {
        return nombres;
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
    public List<Pago> getPagos() {
        return pagos;
    }

    @Override
    public String toString() {
        return "[" + id + "] " + getTipo() + " - " + nombres + " (Doc: " + nroDoc + ")";
    }
}
