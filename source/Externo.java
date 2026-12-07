// Persona ajena a la universidad; no recibe descuento (usa el 0.0 heredado de Persona).
public class Externo extends Persona {
    private static final long serialVersionUID = 7846795445319543729L;

    private String empresa;
    private String ruc;

    // empresa y ruc corresponden a dato1 y dato2 del formulario; el RUC lo valida GestorUsuarios.
    public Externo(int id, String nombres, String nroDoc, String empresa, String ruc) {
        super(id, nombres, nroDoc);
        this.empresa = empresa;
        this.ruc = ruc;
    }

    @Override
    public String getTipo() {
        return "Externo";
    }

    @Override
    public String getDato1() {
        return empresa;
    }
    @Override
    public String getDato2() {
        return ruc;
    }
    @Override
    public void setDatos(String dato1, String dato2) {
        this.empresa = dato1;
        this.ruc = dato2;
    }

    public String getEmpresa() {
        return empresa;
    }
    public String getRuc() {
        return ruc;
    }

    @Override
    public String toString() {
        return super.toString() + formatoDatos("Empresa", "RUC");
    }
}