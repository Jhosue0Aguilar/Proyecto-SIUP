public class RolUsuario extends Rol {
    private static final long serialVersionUID = 6307018618501259746L;

    @Override
    public String getNombre() {
        return "Usuario";
    }

    // Solicita el reembolso de sus propios pagos (GestorPagos comprueba que el pago sea suyo).
    @Override
    public boolean puedeReembolsar() {
        return true;
    }
}
