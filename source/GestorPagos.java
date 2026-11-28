import java.util.*;

public class GestorPagos {
    private final List<Persona> personas = new ArrayList<>();
    private final List<Pago> pagos = new ArrayList<>();
    private final List<ConceptoPago> conceptos = new ArrayList<>();
    private Persona personaSesion;
    private int siguienteIdPersona = 1;
    private int siguienteIdPago = 1;

    private final RepositorioArchivos repositorio = new RepositorioArchivos("personas.txt", "pagos.txt");

    private final Rol rolAdministrador = new Rol("Administrador", EnumSet.allOf(Permiso.class));
    private final Rol rolCajero = new Rol("Cajero",
            EnumSet.of(Permiso.REGISTRAR_PAGO, Permiso.PROCESAR_PAGO, Permiso.VER_TODO));
    private final Rol rolUsuario = new Rol("Usuario", EnumSet.noneOf(Permiso.class));

    public GestorPagos() {
        conceptos.add(new ConceptoPago("Academico", "Matricula", 350.00));
        conceptos.add(new ConceptoPago("Academico", "Pension mensual", 200.00));
        conceptos.add(new ConceptoPago("Administrativo", "Constancia de estudios", 15.00));
        conceptos.add(new ConceptoPago("Servicio", "Alquiler de auditorio", 500.00));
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

    public boolean tienePermiso(Permiso permiso) {
        return personaSesion != null
                && personaSesion.getUsuario() != null
                && personaSesion.getUsuario().getRol().tienePermiso(permiso);
    }

    // personas

    // Registra una persona y le crea un usuario: su usuario y su clave inicial son su nro. de documento.
    // Lanza IllegalArgumentException si los datos no son validos o el documento ya existe.
    public Persona registrarPersona(String tipo, String nombres, String nroDoc, String dato1, String dato2) {
        nombres = limpiar(nombres);
        nroDoc = limpiar(nroDoc);
        dato1 = limpiar(dato1);
        dato2 = limpiar(dato2);

        if (nombres.isEmpty() || dato1.isEmpty() || dato2.isEmpty()) {
            throw new IllegalArgumentException("Completa todos los campos.");
        }
        if (!Validador.validarDocumento(nroDoc)) {
            throw new IllegalArgumentException("El nro. de documento debe tener 8 digitos.");
        }
        if ("Externo".equals(tipo) && !Validador.validarRuc(dato2)) {
            throw new IllegalArgumentException("El RUC debe tener 11 digitos.");
        }
        for (Persona p : personas) {
            if (p.getNroDoc().equals(nroDoc)) {
                throw new IllegalArgumentException("Ya existe una persona registrada con ese documento.");
            }
        }

        Persona p = Persona.crear(tipo, siguienteIdPersona, nombres, nroDoc, dato1, dato2);
        p.setUsuario(new Usuario(nroDoc, nroDoc, rolUsuario));
        siguienteIdPersona++;
        personas.add(p);
        guardarDatos();
        return p;
    }

    private static String limpiar(String s) {
        return s == null ? "" : s.trim();
    }

    // pagos

    public Pago registrarPago(Persona persona, ConceptoPago concepto) {
        if (persona == null || concepto == null) {
            throw new IllegalArgumentException("Elige una persona y un concepto.");
        }
        Usuario registrador = personaSesion == null ? null : personaSesion.getUsuario();
        Pago pago = new Pago(siguienteIdPago++, persona, registrador, concepto);
        persona.agregarPago(pago);
        pagos.add(pago);
        guardarDatos();
        return pago;
    }

    // persistencia

    public void guardarDatos() {
        repositorio.guardarPersonas(personas);
        repositorio.guardarPagos(pagos);
    }

    // Carga los datos guardados. Si todavia no hay ninguno, crea las cuentas de demostracion.
    public void cargarDatos() {
        personas.clear();
        pagos.clear();
        personas.addAll(repositorio.cargarPersonas());
        if (personas.isEmpty()) {
            crearCuentasDemo();
            guardarDatos();
        } else {
            pagos.addAll(repositorio.cargarPagos(personas));
        }
        for (Persona p : personas) siguienteIdPersona = Math.max(siguienteIdPersona, p.getId() + 1);
        for (Pago p : pagos) siguienteIdPago = Math.max(siguienteIdPago, p.getId() + 1);
    }

    private void crearCuentasDemo() {
        Docente d = new Docente(siguienteIdPersona++, "Administrador del sistema", "00000000", "D-001", "Sistemas");
        d.setUsuario(new Usuario("admin", "1234", rolAdministrador));
        personas.add(d);

        Estudiante e = new Estudiante(siguienteIdPersona++, "Yael Mendoza Flores", "71234567", "20250001", "Ing. de Sistemas");
        e.setUsuario(new Usuario("yamenflo", "67123", rolCajero));
        personas.add(e);
    }

    // consultas

    public Persona getPersonaSesion() {
        return personaSesion;
    }

    // Personas que la sesion puede ver: todas con VER_TODO, si no solo la propia.
    public List<Persona> getPersonas() {
        if (tienePermiso(Permiso.VER_TODO)) {
            return new ArrayList<>(personas);
        }
        List<Persona> propias = new ArrayList<>();
        if (personaSesion != null) propias.add(personaSesion);
        return propias;
    }

    // Pagos que la sesion puede ver: todos con VER_TODO, si no solo los propios.
    public List<Pago> getPagos() {
        if (tienePermiso(Permiso.VER_TODO)) {
            return new ArrayList<>(pagos);
        }
        List<Pago> propios = new ArrayList<>();
        for (Pago p : pagos) {
            if (p.getPersona() == personaSesion) propios.add(p);
        }
        return propios;
    }

    public List<ConceptoPago> getConceptos() {
        return conceptos;
    }
}
