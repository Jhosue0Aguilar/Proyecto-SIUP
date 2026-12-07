public class RolAdministrador extends Rol {
    private static final long serialVersionUID = 6115318170297437289L;

    @Override
    public String getNombre() {
        return "Administrador";
    }

    @Override
    public boolean puedeCrearAdmin() {
        return true;
    }
    @Override
    public boolean puedeRegistrarPersona() {
        return true;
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
    public boolean puedeAnularPago() {
        return true;
    }
    @Override
    public boolean puedeAplazarPago() {
        return true;
    }
    @Override
    public boolean puedeAprobarReembolso() {
        return true;
    }
    @Override
    public boolean puedeVerTodo() {
        return true;
    }
    @Override
    public boolean puedeRespaldar() {
        return true;
    }
}
