// Persona ajena a la universidad; no recibe descuento (usa el 0.0 heredado de Persona).
public class Externo extends Persona {
    private String empresa;
    private String ruc;

    // empresa y ruc corresponden a dato1 y dato2 del formulario; el RUC lo valida GestorPagos.
    public Externo(int id, String nombres, String nroDoc, String empresa, String ruc) {
        super(id, nombres, nroDoc);
        this.empresa = empresa;
        this.ruc = ruc;
    }

    @Override
    public String getTipo() {
        return "Externo";
    }

    public String getEmpresa() {
        return empresa;
    }
    public String getRuc() {
        return ruc;
    }

    @Override
    public String toString() {
        return super.toString() + " | Empresa: " + empresa + " | RUC: " + ruc;
    }
}