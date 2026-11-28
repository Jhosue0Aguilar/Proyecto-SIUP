public class Comprobante {
    private static int contador = 1;

    private final String numero;
    private final double total;

    // Comprobante nuevo: toma el siguiente numero (C-0001, C-0002, ...).
    public Comprobante(double total) {
        this.numero = String.format("C-%04d", contador++);
        this.total = total;
    }

    // Comprobante guardado: conserva su numero y evita repetirlo en los nuevos.
    public Comprobante(String numero, double total) {
        this.numero = numero;
        this.total = total;
        int n = Integer.parseInt(numero.substring(2));
        if (n >= contador) contador = n + 1;
    }

    // Devuelve el texto del comprobante.
    public String generar(Pago pago) {
        MetodoPago metodo = pago.getMetodoPago();
        return "===== COMPROBANTE =====\n"
                + "Numero  : " + numero + "\n"
                + "Fecha   : " + pago.getFecha() + "\n"
                + "Cliente : " + pago.getPersona().getNombres() + "\n"
                + "Concepto: " + pago.getConcepto().getNombre() + "\n"
                + "Metodo  : " + metodo.getTipo() + " (Op: " + metodo.getNumeroOp() + ")\n"
                + "Total   : S/ " + String.format("%.2f", total) + "\n"
                + "=======================";
    }

    public String getNumero() {
        return numero;
    }
    public double getTotal() {
        return total;
    }
}
