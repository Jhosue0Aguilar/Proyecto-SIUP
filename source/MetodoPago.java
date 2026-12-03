// Datos de un pago: medio usado y numero de operacion que lo respalda.
public class MetodoPago implements Validable {
    private final String tipo;
    private final String numeroOp;

    public MetodoPago(String tipo, String numeroOp) {
        this.tipo = tipo;
        this.numeroOp = numeroOp;
    }

    // Valido si el tipo no esta vacio y el numero de operacion cumple el formato del Validador.
    @Override
    public boolean validar() {
        return tipo != null && !tipo.trim().isEmpty() && Validador.validarNumeroOp(numeroOp);
    }

    public String getTipo() {
        return tipo;
    }
    public String getNumeroOp() {
        return numeroOp;
    }
}