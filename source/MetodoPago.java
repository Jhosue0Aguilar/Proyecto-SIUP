public class MetodoPago {
    private final String tipo;
    private final String numeroOp;

    public MetodoPago(String tipo, String numeroOp) {
        this.tipo = tipo;
        this.numeroOp = numeroOp;
    }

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
