import java.io.Serializable;

public class Usuario implements Serializable {
    private static final long serialVersionUID = -5876396395500436669L;

    private final String usuario;
    private String claveHash;
    private boolean activo;
    private final Rol rol;

    public Usuario(String usuario, String clave, Rol rol) {
        this.usuario = usuario;
        this.claveHash = clave;
        this.rol = rol;
        this.activo = true;
    }

    public boolean iniciarSesion(String usuario, String clave) {
        return activo && this.usuario.equals(usuario) && claveHash.equals(clave);
    }

    public void cambiarClave(String nueva) {
        if (nueva == null || nueva.isEmpty()) {
            throw new IllegalArgumentException("La clave no puede estar vacia.");
        }
        claveHash = nueva;
    }

    public String getUsuario() {
        return usuario;
    }
    public String getClaveHash() {
        return claveHash;
    }
    public boolean isActivo() {
        return activo;
    }
    public void setActivo(boolean activo) {
        this.activo = activo;
    }
    public Rol getRol() {
        return rol;
    }
}
