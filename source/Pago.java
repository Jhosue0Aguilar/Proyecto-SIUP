import java.time.LocalDate;

public class Pago {
    private final int id;
    private final LocalDate fecha;
    private final double monto;
    private EstadoPago estado;

    private final Persona persona;
    private final Usuario registradoPor;
    private final ConceptoPago concepto;
    private MetodoPago metodoPago;
    private Comprobante comprobante;
    private Reembolso reembolso;

    // Pago nuevo: queda PENDIENTE y el monto sale del concepto (con el descuento de la persona).
    // No se agrega solo a la persona: lo hace GestorPagos.registrarPago.
    public Pago(int id, Persona persona, Usuario registradoPor, ConceptoPago concepto) {
        this(id, LocalDate.now(), concepto.calcularMonto(persona), EstadoPago.PENDIENTE,
                persona, registradoPor, concepto);
    }

    // Constructor completo: lo usa RepositorioArchivos para reconstruir pagos guardados.
    public Pago(int id, LocalDate fecha, double monto, EstadoPago estado,
                Persona persona, Usuario registradoPor, ConceptoPago concepto) {
        this.id = id;
        this.fecha = fecha;
        this.monto = monto;
        this.estado = estado;
        this.persona = persona;
        this.registradoPor = registradoPor;
        this.concepto = concepto;
    }

    // Cobra el pago con el metodo de pago asignado (setMetodoPago). Devuelve el mensaje del resultado.
    public String procesar() {
        if (estado != EstadoPago.PENDIENTE && estado != EstadoPago.RECHAZADO) {
            return "Este pago no se puede procesar (estado: " + estado + ").";
        }
        if (metodoPago == null || !metodoPago.validar()) {
            estado = EstadoPago.RECHAZADO;
            return "Pago RECHAZADO: metodo de pago invalido.";
        }
        estado = EstadoPago.PAGADO;
        comprobante = new Comprobante(monto);
        return "Pago procesado correctamente. Comprobante " + comprobante.getNumero() + ".";
    }

    public String anular() {
        if (estado != EstadoPago.PENDIENTE && estado != EstadoPago.RECHAZADO) {
            return "Solo se pueden anular pagos pendientes o rechazados.";
        }
        estado = EstadoPago.ANULADO;
        return "Pago anulado.";
    }

    // Registra el reembolso y lo aprueba al instante (version simple, sin pasos intermedios).
    public String solicitarReembolso(String motivo) {
        if (estado != EstadoPago.PAGADO) {
            return "Solo se pueden reembolsar pagos en estado PAGADO.";
        }
        if (motivo == null || motivo.trim().isEmpty()) {
            return "Indica el motivo del reembolso.";
        }
        reembolso = new Reembolso(monto, motivo.trim());
        reembolso.aprobar();
        estado = EstadoPago.REEMBOLSADO;
        return "Reembolso aprobado por S/ " + String.format("%.2f", monto) + ".";
    }

    public int getId() {
        return id;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public double getMonto() {
        return monto;
    }
    public EstadoPago getEstado() {
        return estado;
    }
    public Persona getPersona() {
        return persona;
    }
    public Usuario getRegistradoPor() {
        return registradoPor;
    }
    public ConceptoPago getConcepto() {
        return concepto;
    }
    public MetodoPago getMetodoPago() {
        return metodoPago;
    }
    public void setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
    }
    public Comprobante getComprobante() {
        return comprobante;
    }
    public void setComprobante(Comprobante comprobante) {
        this.comprobante = comprobante;
    }
    public Reembolso getReembolso() {
        return reembolso;
    }
    public void setReembolso(Reembolso reembolso) {
        this.reembolso = reembolso;
    }

    @Override
    public String toString() {
        return "#" + id + " | " + fecha + " | " + persona.getNombres() + " | "
                + concepto.getNombre() + " | S/ " + String.format("%.2f", monto) + " | " + estado;
    }
}
