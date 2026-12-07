import java.util.ArrayList;

public class GestorPagos {
    // Opciones del selector de la pantalla de pagos.
    public static final String[] FILTROS = {"Todos", "Pendiente", "Vencido", "Pagado",
            "Anulado", "Reembolsado", "Reembolso solicitado"};

    // Variable de clase (no constante): la comparten todos los gestores y cuenta los pagos
    // registrados desde que se abrio el programa (se reinicia en cada ejecucion).
    private static int registradosEnEjecucion = 0;

    private final ArrayList<Pago> pagos = new ArrayList<>();
    private final ArrayList<ConceptoPago> conceptos = new ArrayList<>();
    private int siguienteIdPago = 1;

    private final RepositorioArchivos repositorio;
    private final GestorUsuarios usuarios;

    public GestorPagos(RepositorioArchivos repositorio, GestorUsuarios usuarios) {
        this.repositorio = repositorio;
        this.usuarios = usuarios;
        conceptos.add(new ConceptoPago("Academico", "Matricula", 350.00));
        conceptos.add(new ConceptoPago("Academico", "Pension mensual", 200.00));
        conceptos.add(new ConceptoPago("Administrativo", "Constancia de estudios", 15.00));
        conceptos.add(new ConceptoPago("Servicio", "Alquiler de auditorio", 500.00));
        cargarDatos();
    }

    // pagos

    // Registra un pago PENDIENTE (o PAGADO si cobrarAhora). fechaLimite vacia = sin fecha limite.
    public Pago registrarPago(Persona persona, ConceptoPago concepto, String metodo,
                              String fechaLimite, boolean cobrarAhora) {
        if (!usuarios.getRolSesion().puedeRegistrarPago()) {
            throw new IllegalStateException("Tu rol no puede registrar pagos.");
        }
        if (persona == null || concepto == null || metodo == null) {
            throw new IllegalArgumentException("Elige una persona, un concepto y un metodo de pago.");
        }
        String limite = fechaLimite == null ? "" : fechaLimite.trim();
        if (limite.isEmpty()) {
            limite = null;
        } else if (!fechaValida(limite)) {
            throw new IllegalArgumentException("La fecha limite debe ser dd/MM/yyyy y no anterior a hoy.");
        }
        Usuario registrador = usuarios.getPersonaSesion().getUsuario();
        Pago pago;
        if (limite == null) {
            pago = new Pago(siguienteIdPago++, persona, registrador, concepto, metodo);
        } else {
            pago = new Pago(siguienteIdPago++, persona, registrador, concepto, metodo, limite);
        }
        if (cobrarAhora) pago.procesar(registrador);
        pagos.add(pago);
        registradosEnEjecucion++;
        guardarDatos();
        return pago;
    }

    // Metodo de clase: se llama sin objeto, GestorPagos.getRegistradosEnEjecucion().
    public static int getRegistradosEnEjecucion() {
        return registradosEnEjecucion;
    }

    // Avisa si la persona ya tiene ese concepto pendiente o pagado (ej: matricula repetida).
    public boolean existeDuplicado(Persona persona, ConceptoPago concepto) {
        for (Pago p : pagos) {
            boolean igual = p.getDniPersona().equals(persona.getNroDoc())
                    && p.getConcepto().getNombre().equals(concepto.getNombre());
            if (igual && (Pago.ESTADO_PENDIENTE.equals(p.getEstado()) || Pago.ESTADO_PAGADO.equals(p.getEstado()))) {
                return true;
            }
        }
        return false;
    }

    // Cada metodo comprueba el permiso del rol y devuelve el mensaje del resultado.

    public String procesarPago(Pago pago, String metodo) {
        if (!usuarios.getRolSesion().puedeProcesarPago()) {
            throw new IllegalStateException("Tu rol no puede procesar pagos.");
        }
        pago.setMetodoPago(metodo);
        String mensaje = pago.procesar(usuarios.getPersonaSesion().getUsuario());
        guardarDatos();
        return mensaje;
    }

    public String anularPago(Pago pago, String motivo) {
        if (!usuarios.getRolSesion().puedeAnularPago()) {
            throw new IllegalStateException("Tu rol no puede anular pagos.");
        }
        String mensaje = pago.anular(motivo);
        guardarDatos();
        return mensaje;
    }

    // La fecha nueva tiene que ser dd/MM/yyyy y no anterior a hoy.
    public String aplazarPago(Pago pago, String nuevaFecha) {
        if (!usuarios.getRolSesion().puedeAplazarPago()) {
            throw new IllegalStateException("Tu rol no puede aplazar pagos.");
        }
        String fecha = nuevaFecha == null ? "" : nuevaFecha.trim();
        if (!fechaValida(fecha)) {
            throw new IllegalArgumentException("La fecha debe ser dd/MM/yyyy y no anterior a hoy.");
        }
        String mensaje = pago.aplazar(fecha);
        guardarDatos();
        return mensaje;
    }

    // Quien solicita el reembolso es quien hizo el pago (el titular), nunca otra persona en su nombre.
    public boolean puedeSolicitarReembolso(Pago pago) {
        return usuarios.getRolSesion().puedeReembolsar()
                && pago.getDniPersona().equals(usuarios.getPersonaSesion().getNroDoc());
    }

    public String solicitarReembolso(Pago pago, String motivo) {
        if (!usuarios.getRolSesion().puedeReembolsar()) {
            throw new IllegalStateException("Tu rol no puede solicitar reembolsos.");
        }
        if (!puedeSolicitarReembolso(pago)) {
            throw new IllegalStateException("Solo quien hizo el pago puede solicitar su reembolso.");
        }
        String mensaje = pago.solicitarReembolso(motivo);
        guardarDatos();
        return mensaje;
    }

    // El administrador aprueba (true) o rechaza (false) la solicitud.
    public String resolverReembolso(Pago pago, boolean aprobar) {
        if (!usuarios.getRolSesion().puedeAprobarReembolso()) {
            throw new IllegalStateException("Tu rol no puede resolver reembolsos.");
        }
        String mensaje = aprobar ? pago.aprobarReembolso() : pago.rechazarReembolso();
        guardarDatos();
        return mensaje;
    }

    private boolean fechaValida(String fecha) {
        return ValidadorFormatos.validarFecha(fecha)
                && ValidadorFormatos.compararFechas(fecha, ValidadorFormatos.hoy()) >= 0;
    }

    // persistencia

    public void guardarDatos() {
        repositorio.guardarPagos(pagos);
    }

    public void cargarDatos() {
        pagos.clear();
        pagos.addAll(repositorio.cargarPagos());
        for (Pago p : pagos) siguienteIdPago = Math.max(siguienteIdPago, p.getId() + 1);
    }

    // consultas

    // Pagos que la sesion puede ver: todos con puedeVerTodo, si no solo los propios.
    public ArrayList<Pago> getPagos() {
        ArrayList<Pago> visibles = new ArrayList<>();
        boolean todo = usuarios.getRolSesion().puedeVerTodo();
        String dni = usuarios.getPersonaSesion().getNroDoc();
        for (int i = pagos.size() - 1; i >= 0; i--) {
            Pago p = pagos.get(i);
            if (todo || p.getDniPersona().equals(dni)) visibles.add(p);
        }
        return visibles;
    }

    // Lo mismo, pero solo los que cumplen la opcion elegida en el selector.
    public ArrayList<Pago> getPagos(String filtro) {
        ArrayList<Pago> resultado = new ArrayList<>();
        for (Pago p : getPagos()) {
            if (cumpleFiltro(p, filtro)) resultado.add(p);
        }
        return resultado;
    }

    private boolean cumpleFiltro(Pago p, String filtro) {
        if (filtro == null || filtro.equals("Todos")) return true;
        if (filtro.equals("Pendiente")) return Pago.ESTADO_PENDIENTE.equals(p.getEstado()) && !p.estaVencido();
        if (filtro.equals("Vencido")) return p.estaVencido();
        if (filtro.equals("Pagado")) return Pago.ESTADO_PAGADO.equals(p.getEstado());
        if (filtro.equals("Anulado")) return Pago.ESTADO_ANULADO.equals(p.getEstado());
        if (filtro.equals("Reembolsado")) return Pago.ESTADO_REEMBOLSADO.equals(p.getEstado());
        if (filtro.equals("Reembolso solicitado")) return p.isSolicitudReembolso();
        return true;
    }

    public ArrayList<ConceptoPago> getConceptos() {
        return conceptos;
    }

    // true si la persona tiene un pago PENDIENTE o un reembolso por resolver.
    public boolean tienePendientes(Persona persona) {
        for (Pago p : pagos) {
            if (p.getDniPersona().equals(persona.getNroDoc())
                    && (Pago.ESTADO_PENDIENTE.equals(p.getEstado()) || p.isSolicitudReembolso())) {
                return true;
            }
        }
        return false;
    }

    // Elimina una persona y su cuenta. Los pagos ya registrados se conservan, pero con pendientes no se permite.
    public void eliminarPersona(Persona persona) {
        if (!usuarios.getRolSesion().puedeRegistrarPersona()) {
            throw new IllegalStateException("Tu rol no puede eliminar cuentas.");
        }
        if (persona.equals(usuarios.getPersonaSesion())) {
            throw new IllegalStateException("No puedes eliminar tu propia cuenta.");
        }
        if (tienePendientes(persona)) {
            throw new IllegalStateException("No se puede eliminar: tiene pagos pendientes o un reembolso por resolver.");
        }
        usuarios.eliminarPersona(persona);
    }

    // Suma los pagos que todavia no se han cobrado (pendientes).
    public double verDeuda(Persona persona) {
        double deuda = 0;
        for (Pago p : pagos) {
            if (p.getDniPersona().equals(persona.getNroDoc()) && Pago.ESTADO_PENDIENTE.equals(p.getEstado())) {
                deuda += p.getMonto();
            }
        }
        return ValidadorFormatos.redondear(deuda);
    }

    // Totales de la parte de arriba: de toda la caja o solo del usuario, segun su rol.

    public double totalRecaudado() {
        return sumar(Pago.ESTADO_PAGADO);
    }

    public double saldoPendiente() {
        return sumar(Pago.ESTADO_PENDIENTE);
    }

    public double totalReembolsado() {
        return sumar(Pago.ESTADO_REEMBOLSADO);
    }

    private double sumar(String estado) {
        double total = 0;
        for (Pago p : getPagos()) {
            if (estado.equals(p.getEstado())) total += p.getMonto();
        }
        return ValidadorFormatos.redondear(total);
    }

    // archivos de texto y respaldo

    // Crea la constancia de un pago PAGADO, por ejemplo C-0001.txt. Devuelve el nombre del archivo.
    public String exportarConstancia(Pago pago) {
        if (!Pago.ESTADO_PAGADO.equals(pago.getEstado())) {
            throw new IllegalStateException("Solo los pagos PAGADOS tienen constancia.");
        }
        return exportar(pago, false);
    }

    // Crea la constancia como pagina HTML, por ejemplo C-0001.html. Devuelve el nombre del archivo.
    public String exportarConstanciaHtml(Pago pago) {
        if (!Pago.ESTADO_PAGADO.equals(pago.getEstado())) {
            throw new IllegalStateException("Solo los pagos PAGADOS tienen constancia.");
        }
        return exportar(pago, true);
    }

    // Escribe cualquier Exportable como texto o como HTML.
    private String exportar(Exportable documento, boolean comoHtml) {
        String nombre = documento.getCodigo() + (comoHtml ? Exportable.EXT_HTML : Exportable.EXT_TEXTO);
        repositorio.exportarTexto(nombre, comoHtml ? documento.formatoHtml() : documento.formatoFilas());
        return nombre;
    }

    // Lee del archivo de texto las filas de la constancia (C-0001.txt). Hay que generarla antes.
    public ArrayList<String> leerConstancia(Pago pago) {
        if (!Pago.ESTADO_PAGADO.equals(pago.getEstado())) {
            throw new IllegalStateException("Solo los pagos PAGADOS tienen constancia.");
        }
        return repositorio.leerTexto(pago.getCodigo() + Exportable.EXT_TEXTO);
    }

    // Crea Reporte_Caja.txt con los totales por estado y por metodo de pago.
    public String exportarReporteCaja() {
        if (!usuarios.getRolSesion().puedeVerTodo()) {
            throw new IllegalStateException("Tu rol no puede generar el reporte de caja.");
        }
        ArrayList<String> filas = new ArrayList<>();
        filas.add("===== REPORTE DE CAJA =====");
        filas.add("Fecha   : " + ValidadorFormatos.hoy());
        filas.add("Cajero  : " + usuarios.getPersonaSesion().getUsuario().getUsuario());
        filas.add("---------------------------");
        filas.add(String.format("%-14s %6s %12s", "ESTADO", "PAGOS", "TOTAL (S/)"));
        for (String estado : Pago.ESTADOS) {
            filas.add(String.format("%-14s %6d %12.2f", estado, contar(estado, null), sumar(estado)));
        }
        filas.add("---------------------------");
        filas.add(String.format("%-14s %6s %12s", "METODO (PAGADOS)", "PAGOS", "TOTAL (S/)"));
        for (String metodo : Pago.METODOS) {
            double total = 0;
            for (Pago p : pagos) {
                if (Pago.ESTADO_PAGADO.equals(p.getEstado()) && metodo.equals(p.getMetodoPago())) total += p.getMonto();
            }
            filas.add(String.format("%-14s %6d %12.2f", metodo,
                    contar(Pago.ESTADO_PAGADO, metodo), ValidadorFormatos.redondear(total)));
        }
        filas.add("---------------------------");
        filas.add(String.format("%-20s %d", "Registrados (sesion)", getRegistradosEnEjecucion()));
        filas.add(String.format("%-20s S/ %.2f", "Total recaudado", totalRecaudado()));
        filas.add(String.format("%-20s S/ %.2f", "Saldo pendiente", saldoPendiente()));
        filas.add(String.format("%-20s S/ %.2f", "Total reembolsado", totalReembolsado()));
        filas.add("===========================");
        repositorio.exportarTexto("Reporte_Caja.txt", filas);
        return "Reporte_Caja.txt";
    }

    private int contar(String estado, String metodo) {
        int n = 0;
        for (Pago p : pagos) {
            if (estado.equals(p.getEstado()) && (metodo == null || metodo.equals(p.getMetodoPago()))) n++;
        }
        return n;
    }

    // Respaldo manual de la ejecucion anterior (solo Administrador).
    public boolean respaldarEjecucionAnterior() {
        if (!usuarios.getRolSesion().puedeRespaldar()) {
            throw new IllegalStateException("Tu rol no puede hacer el respaldo manual.");
        }
        return repositorio.exportarRespaldoAnterior();
    }
}
