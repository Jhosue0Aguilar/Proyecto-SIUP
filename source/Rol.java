import java.util.*;

public class Rol {
    private final String nombre;
    private final Set<Permiso> permisos;

    public Rol(String nombre, Set<Permiso> permisos) {
        this.nombre = nombre;
        this.permisos = new HashSet<>(permisos);
    }

    public boolean tienePermiso(Permiso p) {
        return permisos.contains(p);
    }

    public String getNombre() {
        return nombre;
    }

    public Set<Permiso> getPermisos() {
        return permisos;
    }

    @Override
    public String toString() {
        return nombre + " " + permisos;
    }
}
