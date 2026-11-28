import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;

// Guarda y carga personas y pagos en archivos de texto, una linea por registro y campos separados por "|".
public class RepositorioArchivos {
    private final String rutaPersonas;
    private final String rutaPagos;

    public RepositorioArchivos(String rutaPersonas, String rutaPagos) {
        this.rutaPersonas = rutaPersonas;
        this.rutaPagos = rutaPagos;
    }

    // personas

    // Linea: tipo|id|nombres|nroDoc|dato1|dato2|usuario|clave|activo|rol|permisos
    public void guardarPersonas(List<Persona> personas) {
        List<String> lineas = new ArrayList<>();
        for (Persona p : personas) {
            String dato1 = "";
            String dato2 = "";
            if (p instanceof Estudiante) {
                dato1 = ((Estudiante) p).getCodigo();
                dato2 = ((Estudiante) p).getCarrera();
            } else if (p instanceof Docente) {
                dato1 = ((Docente) p).getCodigo();
                dato2 = ((Docente) p).getDepartamento();
            } else if (p instanceof Externo) {
                dato1 = ((Externo) p).getEmpresa();
                dato2 = ((Externo) p).getRuc();
            }

            Usuario u = p.getUsuario();
            String permisos = "";
            if (u != null) {
                List<String> nombres = new ArrayList<>();
                for (Permiso permiso : u.getRol().getPermisos()) nombres.add(permiso.name());
                permisos = String.join(",", nombres);
            }
            lineas.add(unir(p.getTipo(), p.getId(), p.getNombres(), p.getNroDoc(), dato1, dato2,
                    u == null ? "" : u.getUsuario(),
                    u == null ? "" : u.getClaveHash(),
                    u == null ? "" : u.isActivo(),
                    u == null ? "" : u.getRol().getNombre(),
                    permisos));
        }
        escribir(rutaPersonas, lineas);
    }

    public List<Persona> cargarPersonas() {
        List<Persona> personas = new ArrayList<>();
        for (String linea : leer(rutaPersonas)) {
            String[] c = linea.split("\\|", -1);
            Persona p = Persona.crear(c[0], Integer.parseInt(c[1]), c[2], c[3], c[4], c[5]);
            if (!c[6].isEmpty()) {
                Set<Permiso> permisos = new HashSet<>();
                if (!c[10].isEmpty()) {
                    for (String nombre : c[10].split(",")) permisos.add(Permiso.valueOf(nombre));
                }
                Usuario u = new Usuario(c[6], c[7], new Rol(c[9], permisos));
                u.setActivo(Boolean.parseBoolean(c[8]));
                p.setUsuario(u);
            }
            personas.add(p);
        }
        return personas;
    }

    // pagos

    // Linea: id|fecha|idPersona|registradoPor|conceptoTipo|conceptoNombre|conceptoMonto|monto|estado
    //        |metodoTipo|numeroOp|compNumero|compTotal|reembMonto|reembMotivo|reembFecha|reembAprobado
    public void guardarPagos(List<Pago> pagos) {
        List<String> lineas = new ArrayList<>();
        for (Pago p : pagos) {
            MetodoPago m = p.getMetodoPago();
            Comprobante c = p.getComprobante();
            Reembolso r = p.getReembolso();
            lineas.add(unir(p.getId(), p.getFecha(), p.getPersona().getId(),
                    p.getRegistradoPor() == null ? "" : p.getRegistradoPor().getUsuario(),
                    p.getConcepto().getTipo(), p.getConcepto().getNombre(), p.getConcepto().getMonto(),
                    p.getMonto(), p.getEstado(),
                    m == null ? "" : m.getTipo(), m == null ? "" : m.getNumeroOp(),
                    c == null ? "" : c.getNumero(), c == null ? "" : c.getTotal(),
                    r == null ? "" : r.getMonto(), r == null ? "" : r.getMotivo(),
                    r == null ? "" : r.getFecha(), r == null ? "" : r.isAprobado()));
        }
        escribir(rutaPagos, lineas);
    }

    // Reconstruye los pagos guardados y los agrega a la persona a la que pertenecen.
    public List<Pago> cargarPagos(List<Persona> personas) {
        List<Pago> pagos = new ArrayList<>();
        for (String linea : leer(rutaPagos)) {
            String[] c = linea.split("\\|", -1);
            Persona persona = buscarPersona(personas, Integer.parseInt(c[2]));
            if (persona == null) continue;

            ConceptoPago concepto = new ConceptoPago(c[4], c[5], Double.parseDouble(c[6]));
            Pago pago = new Pago(Integer.parseInt(c[0]), LocalDate.parse(c[1]), Double.parseDouble(c[7]),
                    EstadoPago.valueOf(c[8]), persona, buscarUsuario(personas, c[3]), concepto);
            if (!c[9].isEmpty()) {
                pago.setMetodoPago(new MetodoPago(c[9], c[10]));
            }
            if (!c[11].isEmpty()) {
                pago.setComprobante(new Comprobante(c[11], Double.parseDouble(c[12])));
            }
            if (!c[13].isEmpty()) {
                Reembolso r = new Reembolso(Double.parseDouble(c[13]), c[14], LocalDate.parse(c[15]));
                if (Boolean.parseBoolean(c[16])) r.aprobar();
                pago.setReembolso(r);
            }
            persona.agregarPago(pago);
            pagos.add(pago);
        }
        return pagos;
    }

    // auxiliares

    private Persona buscarPersona(List<Persona> personas, int id) {
        for (Persona p : personas) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    private Usuario buscarUsuario(List<Persona> personas, String nombreUsuario) {
        for (Persona p : personas) {
            if (p.getUsuario() != null && p.getUsuario().getUsuario().equals(nombreUsuario)) return p.getUsuario();
        }
        return null;
    }

    // Une los campos con "|" (un "|" o salto de linea dentro de un texto se cambia por un espacio).
    private String unir(Object... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) sb.append('|');
            sb.append(String.valueOf(campos[i]).replaceAll("[|\\r\\n]", " "));
        }
        return sb.toString();
    }

    private List<String> leer(String ruta) {
        Path path = Paths.get(ruta);
        List<String> lineas = new ArrayList<>();
        if (!Files.exists(path)) return lineas;
        try {
            for (String linea : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                if (!linea.trim().isEmpty()) lineas.add(linea);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo " + ruta + ".", e);
        }
        return lineas;
    }

    private void escribir(String ruta, List<String> lineas) {
        try {
            Files.write(Paths.get(ruta), lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar el archivo " + ruta + ".", e);
        }
    }
}
