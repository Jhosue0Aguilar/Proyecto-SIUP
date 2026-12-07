public class Docente extends Persona {
    private static final long serialVersionUID = -191050762080071938L;

    // Descuento de docente como fraccion (0.10 = 10 %).
    public static final double DESCUENTO = 0.10;

    private String codigo;
    private String departamento;

    public Docente(int id, String nombres, String nroDoc, String codigo, String departamento) {
        super(id, nombres, nroDoc);
        this.codigo = codigo;
        this.departamento = departamento;
    }

    @Override
    public double getDescuento() {
        return DESCUENTO;
    }

    @Override
    public String getTipo() {
        return "Docente";
    }

    @Override
    public String getDato1() {
        return codigo;
    }
    @Override
    public String getDato2() {
        return departamento;
    }
    @Override
    public void setDatos(String dato1, String dato2) {
        this.codigo = dato1;
        this.departamento = dato2;
    }

    public String getCodigo() {
        return codigo;
    }
    public String getDepartamento() {
        return departamento;
    }

    @Override
    public String toString() {
        return super.toString() + formatoDatos("Codigo", "Depto");
    }
}
