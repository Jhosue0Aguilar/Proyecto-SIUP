import java.time.LocalDate;

public class Reembolso {
    private final double monto;
    private final String motivo;
    private final LocalDate fecha;
    private boolean aprobado;

    public Reembolso(double monto, String motivo) {
        this(monto, motivo, LocalDate.now());
    }

    // Constructor con fecha: lo usa RepositorioArchivos para reconstruir reembolsos guardados.
    public Reembolso(double monto, String motivo, LocalDate fecha) {
        this.monto = monto;
        this.motivo = motivo;
        this.fecha = fecha;
    }

    public void aprobar() {
        aprobado = true;
    }

    public double getMonto() {
        return monto;
    }
    public String getMotivo() {
        return motivo;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public boolean isAprobado() {
        return aprobado;
    }
}
