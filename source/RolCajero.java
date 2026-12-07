public class RolCajero extends Rol {
    private static final long serialVersionUID = 7630096626306264999L;

    @Override
    public String getNombre() {
        return "Cajero";
    }

    @Override
    public boolean puedeRegistrarPago() {
        return true;
    }
    @Override
    public boolean puedeProcesarPago() {
        return true;
    }
    @Override
    public boolean puedeAplazarPago() {
        return true;
    }
    @Override
    public boolean puedeVerTodo() {
        return true;
    }
}
