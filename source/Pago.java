import java.io.Serializable;
import java.util.ArrayList;

public class Pago implements Serializable, Exportable {
    private static final long serialVersionUID = -3550344219845281879L;

    public static final String ESTADO_PENDIENTE = "PENDIENTE";
    public static final String ESTADO_PAGADO = "PAGADO";
    public static final String ESTADO_ANULADO = "ANULADO";
    public static final String ESTADO_REEMBOLSADO = "REEMBOLSADO";
    public static final String[] ESTADOS = {ESTADO_PENDIENTE, ESTADO_PAGADO, ESTADO_ANULADO, ESTADO_REEMBOLSADO};

    public static final String METODO_EFECTIVO = "Efectivo";
    public static final String METODO_TARJETA = "Tarjeta";
    public static final String METODO_YAPE_PLIN = "Yape/Plin";
    public static final String METODO_TRANSFERENCIA = "Transferencia";
    public static final String[] METODOS = {METODO_EFECTIVO, METODO_TARJETA, METODO_YAPE_PLIN, METODO_TRANSFERENCIA};

    public static final String SIN_MOTIVO = "Sin motivo especificado";

    private final int id;
    private final String fecha;
    private final double monto;
    private String estado;

    // Datos de la persona guardados como texto, asi pagos.dat no depende de personas.dat.
    private final String dniPersona;
    private final String nombrePersona;
    private final String tipoPersona;
    private final String registradoPor;
    private final ConceptoPago concepto;
    private final double descuento;
    private String metodoPago;
    private String fechaPago;
    private String cobradoPor;
    private String fechaLimite;
    private String motivo;
    private boolean solicitudReembolso;
    private String motivoReembolso;

    // Pago nuevo: queda PENDIENTE y el monto sale del concepto (con el descuento de la persona).
    // fechaLimite puede ser null si el pago no tiene fecha limite.
    public Pago(int id, Persona persona, Usuario registradoPor, ConceptoPago concepto,
                String metodoPago, String fechaLimite) {
        this.id = id;
        this.fecha = ValidadorFormatos.hoy();
        this.monto = concepto.calcularMonto(persona);
        this.estado = ESTADO_PENDIENTE;
        this.dniPersona = persona.getNroDoc();
        this.nombrePersona = persona.getNombres();
        this.tipoPersona = persona.getTipo();
        this.registradoPor = registradoPor.getUsuario();
        this.concepto = concepto;
        this.descuento = persona.getDescuento();
        this.metodoPago = metodoPago;
        this.fechaLimite = fechaLimite;
    }

    // Constructor sobrecargado: pago sin fecha limite (llama al constructor completo con null).
    public Pago(int id, Persona persona, Usuario registradoPor, ConceptoPago concepto,
                String metodoPago) {
        this(id, persona, registradoPor, concepto, metodoPago, null);
    }

    // Cobra el pago con el metodo de pago asignado (setMetodoPago). Devuelve el mensaje del resultado.
    public String procesar(Usuario cobrador) {
        if (!ESTADO_PENDIENTE.equals(estado)) {
            return "Este pago no se puede procesar (estado: " + estado + ").";
        }
        estado = ESTADO_PAGADO;
        fechaPago = ValidadorFormatos.hoy();
        cobradoPor = cobrador.getUsuario();
        return "Pago procesado correctamente. Constancia " + getCodigo() + ".";
    }

    public String anular(String motivo) {
        if (!ESTADO_PENDIENTE.equals(estado)) {
            return "Solo se pueden anular pagos pendientes.";
        }
        this.motivo = textoOSinMotivo(motivo);
        estado = ESTADO_ANULADO;
        return "Pago anulado.";
    }

    // Cambia la fecha limite de un pago pendiente.
    public String aplazar(String nuevaFecha) {
        if (!ESTADO_PENDIENTE.equals(estado)) {
            return "Solo se pueden aplazar pagos pendientes.";
        }
        fechaLimite = nuevaFecha;
        return "Nueva fecha limite: " + nuevaFecha + ".";
    }

    // Deja la solicitud pendiente; el administrador la aprueba o la rechaza despues.
    public String solicitarReembolso(String motivo) {
        if (!ESTADO_PAGADO.equals(estado)) {
            return "Solo se pueden reembolsar pagos en estado PAGADO.";
        }
        if (solicitudReembolso) {
            return "Este pago ya tiene un reembolso solicitado.";
        }
        motivoReembolso = textoOSinMotivo(motivo);
        solicitudReembolso = true;
        return "Reembolso solicitado. Queda pendiente de aprobacion.";
    }

    public String aprobarReembolso() {
        if (!solicitudReembolso) {
            return "Este pago no tiene un reembolso solicitado.";
        }
        solicitudReembolso = false;
        estado = ESTADO_REEMBOLSADO;
        return "Reembolso aprobado por S/ " + String.format("%.2f", monto) + ".";
    }

    public String rechazarReembolso() {
        if (!solicitudReembolso) {
            return "Este pago no tiene un reembolso solicitado.";
        }
        solicitudReembolso = false;
        return "Solicitud de reembolso rechazada.";
    }

    private String textoOSinMotivo(String texto) {
        if (texto == null || texto.trim().isEmpty()) return SIN_MOTIVO;
        return texto.trim();
    }

    // Vencido: sigue pendiente y su fecha limite ya paso.
    public boolean estaVencido() {
        return ESTADO_PENDIENTE.equals(estado) && ValidadorFormatos.estaVencida(fechaLimite);
    }

    public String getEtiquetaEstado() {
        if (estaVencido()) return "PENDIENTE [VENCIDO]";
        return estado;
    }

    // Codigo correlativo: C-0001, C-0002, ...
    @Override
    public String getCodigo() {
        return String.format("C-%04d", id);
    }

    // Filas de la constancia (base, descuento y total) que se escriben con PrintWriter.
    @Override
    public ArrayList<String> formatoFilas() {
        ArrayList<String> filas = new ArrayList<>();
        filas.add("===== CONSTANCIA =====");
        filas.add(String.format("%-10s: %s", "Numero", getCodigo()));
        filas.add(String.format("%-10s: %s", "Fecha", fechaPago));
        filas.add(String.format("%-10s: %s", "Cliente", nombrePersona));
        filas.add(String.format("%-10s: %s", "DNI", dniPersona));
        filas.add(String.format("%-10s: %s", "Tipo", tipoPersona));
        filas.add(String.format("%-10s: %s", "Concepto", concepto.getNombre()));
        filas.add(String.format("%-10s: %s", "Metodo", metodoPago));
        filas.add(String.format("%-10s: %s", "Cajero", cobradoPor));
        filas.add("----------------------");
        filas.add(String.format("%-10s: S/ %.2f", "Base", concepto.getMonto()));
        filas.add(String.format("%-10s: %d%% (- S/ %.2f)", "Descuento",
                Math.round(descuento * 100), concepto.getMonto() - monto));
        filas.add(String.format("%-10s: S/ %.2f", "Total", monto));
        filas.add("======================");
        return filas;
    }

    // Constancia como pagina HTML (el mismo contenido que la de texto, en una tabla).
    @Override
    public ArrayList<String> formatoHtml() {
        ArrayList<String> html = new ArrayList<>();
        html.add("<!DOCTYPE html>");
        html.add("<html>");
        html.add("<head>");
        html.add("<meta charset=\"UTF-8\">");
        html.add("<title>Constancia " + getCodigo() + "</title>");
        html.add("</head>");
        html.add("<body>");
        html.add("<h1>CONSTANCIA " + getCodigo() + "</h1>");
        html.add("<table border=\"1\" cellpadding=\"6\" cellspacing=\"0\">");
        html.add(filaHtml("Fecha", fechaPago));
        html.add(filaHtml("Cliente", nombrePersona));
        html.add(filaHtml("DNI", dniPersona));
        html.add(filaHtml("Tipo", tipoPersona));
        html.add(filaHtml("Concepto", concepto.getNombre()));
        html.add(filaHtml("Metodo", metodoPago));
        html.add(filaHtml("Cajero", cobradoPor));
        html.add(filaHtml("Base", String.format("S/ %.2f", concepto.getMonto())));
        html.add(filaHtml("Descuento", String.format("%d%% (- S/ %.2f)",
                Math.round(descuento * 100), concepto.getMonto() - monto)));
        html.add(filaHtml("Total", String.format("S/ %.2f", monto)));
        html.add("</table>");
        html.add("</body>");
        html.add("</html>");
        return html;
    }

    private String filaHtml(String titulo, String valor) {
        return "<tr><th align=\"left\">" + ValidadorFormatos.escaparHtml(titulo) + "</th><td>"
                + ValidadorFormatos.escaparHtml(valor) + "</td></tr>";
    }

    public int getId() {
        return id;
    }
    public String getFecha() {
        return fecha;
    }
    public double getMonto() {
        return monto;
    }
    public String getEstado() {
        return estado;
    }
    public String getDniPersona() {
        return dniPersona;
    }
    public String getNombrePersona() {
        return nombrePersona;
    }
    public String getRegistradoPor() {
        return registradoPor;
    }
    public ConceptoPago getConcepto() {
        return concepto;
    }
    public String getMetodoPago() {
        return metodoPago;
    }
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }
    public String getFechaPago() {
        return fechaPago;
    }
    public String getCobradoPor() {
        return cobradoPor;
    }
    public String getFechaLimite() {
        return fechaLimite;
    }
    public String getMotivo() {
        return motivo;
    }
    public boolean isSolicitudReembolso() {
        return solicitudReembolso;
    }
    public String getMotivoReembolso() {
        return motivoReembolso;
    }

    @Override
    public String toString() {
        return "#" + id + " | " + fecha + " | " + nombrePersona + " | "
                + concepto.getNombre() + " | S/ " + String.format("%.2f", monto) + " | " + estado;
    }
}
