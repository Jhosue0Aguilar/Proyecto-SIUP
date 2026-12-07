public class Estudiante extends Persona {
    private static final long serialVersionUID = -9065747730848556153L;

    // Descuento de estudiante como fraccion (0.20 = 20 %). Cambia el valor aqui si hace falta.
    public static final double DESCUENTO = 0.20;

    private String codigo;
    private String carrera;

    public Estudiante(int id, String nombres, String nroDoc, String codigo, String carrera) {
        super(id, nombres, nroDoc);
        this.codigo = codigo;
        this.carrera = carrera;
    }

    @Override
    public double getDescuento() {
        return DESCUENTO;
    }

    @Override
    public String getTipo() {
        return "Estudiante";
    }

    @Override
    public String getDato1() {
        return codigo;
    }
    @Override
    public String getDato2() {
        return carrera;
    }
    @Override
    public void setDatos(String dato1, String dato2) {
        this.codigo = dato1;
        this.carrera = dato2;
    }

    public String getCodigo() {
        return codigo;
    }
    public String getCarrera() {
        return carrera;
    }

    @Override
    public String toString() {
        return super.toString() + formatoDatos("Codigo", "Carrera");
    }
}
