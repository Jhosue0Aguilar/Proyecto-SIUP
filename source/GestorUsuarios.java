import java.util.ArrayList;
import java.util.HashMap;

public class GestorUsuarios {
    // Opciones del selector "Ordenar por" de la pantalla de personas.
    public static final String[] ORDENES = {"Registro", "Nombre", "Documento", "Tipo"};

    private final ArrayList<Persona> personas = new ArrayList<>();
    // Indice por documento: permite saber en un paso si un DNI ya esta registrado.
    private final HashMap<String, Persona> porDocumento = new HashMap<>();
    private Persona personaSesion;
    private int siguienteIdPersona = 1;

    private final RepositorioArchivos repositorio;

    public GestorUsuarios(RepositorioArchivos repositorio) {
        this.repositorio = repositorio;
        cargarDatos();
    }

    // sesion

    public boolean iniciarSesion(String usuario, String clave) {
        for (Persona p : personas) {
            if (p.getUsuario() != null && p.getUsuario().iniciarSesion(usuario, clave)) {
                personaSesion = p;
                return true;
            }
        }
        return false;
    }

    public void cerrarSesion() {
        personaSesion = null;
    }

    public Rol getRolSesion() {
        if (personaSesion == null || personaSesion.getUsuario() == null) {
            throw new IllegalStateException("No hay sesion iniciada.");
        }
        return personaSesion.getUsuario().getRol();
    }

    // Cualquier usuario puede cambiar su propia clave.
    public void cambiarClave(String actual, String nueva) {
        Usuario u = personaSesion.getUsuario();
        if (!u.getClaveHash().equals(actual)) {
            throw new IllegalArgumentException("La clave actual no es correcta.");
        }
        u.cambiarClave(nueva);
        guardarDatos();
    }

    // personas

    // Registra una persona y le crea un usuario: su usuario es su nro. de documento y su clave inicial
    // tambien, salvo que se indique otra. Solo un Administrador puede crear otro Administrador.
    // Lanza IllegalArgumentException si los datos no son validos o el documento ya existe.
    public Persona registrarPersona(String tipo, String nombres, String nroDoc, String dato1, String dato2,
                                    String clave, Rol rol) {
        if (!getRolSesion().puedeRegistrarPersona()) {
            throw new IllegalStateException("Tu rol no puede registrar personas.");
        }
        if (rol instanceof RolAdministrador && !getRolSesion().puedeCrearAdmin()) {
            throw new IllegalStateException("Solo un Administrador puede crear cuentas de Administrador.");
        }
        return crearPersona(tipo, nombres, nroDoc, dato1, dato2, clave, rol);
    }

    // Autoregistro desde la pantalla de login: no hay sesion iniciada, asi que no se pide permiso, pero la
    // cuenta siempre se crea con rol Usuario (nadie se da a si mismo Cajero o Administrador) y la clave
    // es obligatoria (no se usa el documento como clave por defecto).
    // Lanza IllegalArgumentException si los datos no son validos o el documento ya existe.
    public Persona registrarUsuarioNuevo(String tipo, String nombres, String nroDoc, String dato1, String dato2,
                                         String clave) {
        if (clave == null || clave.isEmpty()) {
            throw new IllegalArgumentException("Define una clave para tu cuenta.");
        }
        return crearPersona(tipo, nombres, nroDoc, dato1, dato2, clave, new RolUsuario());
    }

    // Validacion y alta compartidas por el registro hecho por un administrador/cajero y por el autoregistro.
    private Persona crearPersona(String tipo, String nombres, String nroDoc, String dato1, String dato2,
                                 String clave, Rol rol) {
        nombres = limpiar(nombres);
        nroDoc = limpiar(nroDoc);
        dato1 = limpiar(dato1);
        dato2 = limpiar(dato2);

        if (nombres.isEmpty() || dato1.isEmpty() || dato2.isEmpty()) {
            throw new IllegalArgumentException("Completa todos los campos.");
        }
        if (!ValidadorFormatos.validarDocumento(nroDoc)) {
            throw new IllegalArgumentException("El nro. de documento debe tener 8 digitos.");
        }
        if ("Externo".equals(tipo) && !ValidadorFormatos.validarRuc(dato2)) {
            throw new IllegalArgumentException("El RUC debe tener 11 digitos.");
        }
        if (porDocumento.containsKey(nroDoc)) {
            throw new IllegalArgumentException("Ya existe una persona registrada con ese documento.");
        }

        Persona p = Persona.crear(tipo, siguienteIdPersona, nombres, nroDoc, dato1, dato2);
        if (clave == null || clave.isEmpty()) clave = nroDoc;
        p.setUsuario(new Usuario(nroDoc, clave, rol));
        siguienteIdPersona++;
        personas.add(p);
        porDocumento.put(nroDoc, p);
        guardarDatos();
        return p;
    }

    // Cambia nombres y los dos datos propios (el documento no cambia).
    public void editarPersona(Persona p, String nombres, String dato1, String dato2) {
        if (!getRolSesion().puedeRegistrarPersona()) {
            throw new IllegalStateException("Tu rol no puede editar personas.");
        }
        nombres = limpiar(nombres);
        dato1 = limpiar(dato1);
        dato2 = limpiar(dato2);
        if (nombres.isEmpty() || dato1.isEmpty() || dato2.isEmpty()) {
            throw new IllegalArgumentException("Completa todos los campos.");
        }
        if (p instanceof Externo && !ValidadorFormatos.validarRuc(dato2)) {
            throw new IllegalArgumentException("El RUC debe tener 11 digitos.");
        }
        p.setNombres(nombres);
        p.setDatos(dato1, dato2);
        guardarDatos();
    }

    // Activa o desactiva la cuenta de una persona.
    public void cambiarEstado(Persona p) {
        if (!getRolSesion().puedeRegistrarPersona()) {
            throw new IllegalStateException("Tu rol no puede activar ni desactivar personas.");
        }
        if (p.equals(personaSesion)) {
            throw new IllegalStateException("No puedes desactivar tu propia cuenta.");
        }
        p.getUsuario().setActivo(!p.getUsuario().isActivo());
        guardarDatos();
    }

    // Elimina la persona y su cuenta. Sus pagos antiguos se conservan (guardan su nombre y DNI como texto).
    // Quien llama debe comprobar antes que no tenga pagos pendientes (lo hace GestorPagos.eliminarPersona).
    public void eliminarPersona(Persona p) {
        if (!getRolSesion().puedeRegistrarPersona()) {
            throw new IllegalStateException("Tu rol no puede eliminar cuentas.");
        }
        if (p.equals(personaSesion)) {
            throw new IllegalStateException("No puedes eliminar tu propia cuenta.");
        }
        int posicion = personas.indexOf(p);
        if (posicion < 0) {
            throw new IllegalArgumentException("Esa persona ya no existe.");
        }
        personas.remove(posicion);
        porDocumento.remove(p.getNroDoc());
        guardarDatos();
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }

    // persistencia

    public void guardarDatos() {
        repositorio.guardarPersonas(personas);
    }

    // Carga los datos guardados. Si todavia no hay ninguno, crea las cuentas de demostracion.
    public void cargarDatos() {
        personas.clear();
        personas.addAll(repositorio.cargarPersonas());
        if (personas.isEmpty()) {
            crearCuentasDemo();
            guardarDatos();
        }
        porDocumento.clear();
        for (Persona p : personas) {
            siguienteIdPersona = Math.max(siguienteIdPersona, p.getId() + 1);
            porDocumento.put(p.getNroDoc(), p);
        }
    }

    private void crearCuentasDemo() {
        Docente d = new Docente(siguienteIdPersona++, "Administrador del sistema", "00000000", "D-001", "Sistemas");
        d.setUsuario(new Usuario("admin", "1234", new RolAdministrador()));
        personas.add(d);

        Estudiante e = new Estudiante(siguienteIdPersona++, "Yael Mendoza Flores", "71234567", "20250001", "Ing. de Sistemas");
        e.setUsuario(new Usuario("yamenflo", "67123", new RolCajero()));
        personas.add(e);
    }

    // consultas

    public Persona getPersonaSesion() {
        return personaSesion;
    }

    // Personas que la sesion puede ver: todas con puedeVerTodo, si no solo la propia.
    public ArrayList<Persona> getPersonas() {
        if (getRolSesion().puedeVerTodo()) {
            return new ArrayList<>(personas);
        }
        ArrayList<Persona> propias = new ArrayList<>();
        if (personaSesion != null) propias.add(personaSesion);
        return propias;
    }

    // Personas visibles cuyo nombre o documento contiene el texto (texto vacio = todas), en orden de registro.
    public ArrayList<Persona> buscar(String texto) {
        return buscar(texto, "Registro");
    }

    // Lo mismo, pero ordenado segun ORDENES. Si el texto es un documento completo (8 digitos) se usa
    // busqueda binaria sobre la lista ordenada por documento.
    public ArrayList<Persona> buscar(String texto, String orden) {
        String t = texto == null ? "" : texto.trim().toLowerCase();
        ArrayList<Persona> resultado = new ArrayList<>();
        if (ValidadorFormatos.validarDocumento(t)) {
            ArrayList<Persona> visibles = getPersonas();
            Ordenador.insercionPorDocumento(visibles);
            int posicion = Ordenador.busquedaBinaria(visibles, t);
            if (posicion >= 0) resultado.add(visibles.get(posicion));
            return resultado;
        }
        for (Persona p : getPersonas()) {
            if (t.isEmpty() || p.getNombres().toLowerCase().contains(t) || p.getNroDoc().contains(t)) {
                resultado.add(p);
            }
        }
        ordenar(resultado, orden);
        return resultado;
    }

    // Ordena la lista segun la opcion elegida: Nombre (burbuja), Documento (insercion) o Tipo (seleccion).
    // "Registro" la deja como esta.
    public void ordenar(ArrayList<Persona> lista, String orden) {
        if ("Nombre".equals(orden)) {
            Ordenador.burbujaPorNombre(lista);
        } else if ("Documento".equals(orden)) {
            Ordenador.insercionPorDocumento(lista);
        } else if ("Tipo".equals(orden)) {
            Ordenador.seleccionPorTipo(lista);
        }
    }

    // Personas activas visibles, para elegir el titular de un pago.
    public ArrayList<Persona> getPersonasActivas() {
        ArrayList<Persona> activas = new ArrayList<>();
        for (Persona p : getPersonas()) {
            if (p.getUsuario() == null || p.getUsuario().isActivo()) activas.add(p);
        }
        return activas;
    }
}
