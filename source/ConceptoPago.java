import java.io.Serializable;

public class ConceptoPago implements Serializable {
    private static final long serialVersionUID = -6468467100676313439L;

    private final String tipo;
    private final String nombre;
    private final double monto;

    public ConceptoPago(String tipo, String nombre, double monto) {
        this.tipo = tipo;
        this.nombre = nombre;
        this.monto = monto;
    }

    // Monto a cobrar a esa persona, aplicando su descuento y redondeando a 2 decimales.
    public double calcularMonto(Persona persona) {
        double total = monto * (1 - persona.getDescuento());
        return Math.round(total * 100.0) / 100.0;
    }

    public String getTipo() {
        return tipo;
    }
    public String getNombre() {
        return nombre;
    }
    public double getMonto() {
        return monto;
    }

    @Override
    public String toString() {
        return nombre + " (" + tipo + ") - S/ " + String.format("%.2f", monto);
    }
}
