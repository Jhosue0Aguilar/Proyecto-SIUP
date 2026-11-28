public class Estudiante extends Persona {
    // Descuento de estudiante como fraccion (0.10 = 10 %). Cambia el valor aqui si hace falta.
    public static final double DESCUENTO = 0.10;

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

    public String getCodigo() {
        return codigo;
    }
    public String getCarrera() {
        return carrera;
    }

    @Override
    public String toString() {
        return super.toString() + " | Codigo: " + codigo + " | Carrera: " + carrera;
    }
}
