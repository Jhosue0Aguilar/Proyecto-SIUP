import java.io.Serializable;

public abstract class Rol implements Serializable {
    private static final long serialVersionUID = -8092962787099828829L;

    public abstract String getNombre();

    // Cada rol redefine lo que puede hacer; por defecto no puede nada.
    public boolean puedeCrearAdmin() {
        return false;
    }
    public boolean puedeRegistrarPersona() {
        return false;
    }
    public boolean puedeRegistrarPago() {
        return false;
    }
    public boolean puedeProcesarPago() {
        return false;
    }
    public boolean puedeAnularPago() {
        return false;
    }
    public boolean puedeAplazarPago() {
        return false;
    }
    public boolean puedeReembolsar() {
        return false;
    }
    public boolean puedeAprobarReembolso() {
        return false;
    }
    public boolean puedeVerTodo() {
        return false;
    }
    public boolean puedeRespaldar() {
        return false;
    }

    @Override
    public String toString() {
        return getNombre();
    }
}
