import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

// Guarda y carga personas y pagos en archivos binarios (.dat) con ObjectOutputStream y ObjectInputStream.
// Antes de cada escritura copia el archivo a su _bak.dat y al arrancar recupera desde ahi si esta danado.
public class RepositorioArchivos {
    private final String rutaPersonas;
    private final String rutaPagos;
    private final ArrayList<String> avisos = new ArrayList<>();

    public RepositorioArchivos(String rutaPersonas, String rutaPagos) {
        this.rutaPersonas = rutaPersonas;
        this.rutaPagos = rutaPagos;
    }

    // personas

    public void guardarPersonas(ArrayList<Persona> personas) {
        escribir(rutaPersonas, new ArrayList<Persona>(personas));
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Persona> cargarPersonas() {
        Object datos = leer(rutaPersonas);
        if (datos == null) return new ArrayList<Persona>();
        return (ArrayList<Persona>) datos;
    }

    // pagos

    public void guardarPagos(ArrayList<Pago> pagos) {
        escribir(rutaPagos, new ArrayList<Pago>(pagos));
    }

    @SuppressWarnings("unchecked")
    public ArrayList<Pago> cargarPagos() {
        Object datos = leer(rutaPagos);
        if (datos == null) return new ArrayList<Pago>();
        return (ArrayList<Pago>) datos;
    }

    // respaldo de la ejecucion anterior

    // Se llama al arrancar, antes de cargar: guarda los archivos tal como quedaron la vez pasada.
    public void guardarEstadoAnterior() {
        copiarMejor(rutaPersonas, nombreAnterior(rutaPersonas));
        copiarMejor(rutaPagos, nombreAnterior(rutaPagos));
    }

    // Boton del administrador: deja una copia aparte del estado anterior. false si todavia no hay.
    public boolean exportarRespaldoAnterior() {
        boolean hayPersonas = new File(nombreAnterior(rutaPersonas)).exists();
        boolean hayPagos = new File(nombreAnterior(rutaPagos)).exists();
        if (!hayPersonas && !hayPagos) return false;
        if (hayPersonas) copiar(nombreAnterior(rutaPersonas), "respaldo_manual_" + rutaPersonas);
        if (hayPagos) copiar(nombreAnterior(rutaPagos), "respaldo_manual_" + rutaPagos);
        return true;
    }

    // archivos de texto

    // Escribe un archivo de texto, una fila por linea.
    public void exportarTexto(String nombreArchivo, ArrayList<String> filas) {
        PrintWriter salida = null;
        try {
            salida = new PrintWriter(nombreArchivo);
            for (String fila : filas) {
                salida.println(fila);
            }
        } catch (FileNotFoundException e) {
            throw new IllegalStateException("No se pudo crear el archivo " + nombreArchivo + ".");
        } finally {
            if (salida != null) salida.close();
        }
    }

    // Lee un archivo de texto con Scanner y FileReader y devuelve una fila por linea.
    public ArrayList<String> leerTexto(String nombreArchivo) {
        ArrayList<String> filas = new ArrayList<>();
        Scanner entrada = null;
        try {
            entrada = new Scanner(new FileReader(nombreArchivo));
            while (entrada.hasNextLine()) {
                filas.add(entrada.nextLine());
            }
        } catch (FileNotFoundException e) {
            throw new IllegalStateException("No se encontro el archivo " + nombreArchivo + ".");
        } finally {
            if (entrada != null) entrada.close();
        }
        return filas;
    }

    // Avisos de archivos danados o recuperados, para mostrarlos al iniciar.
    public ArrayList<String> getAvisos() {
        return avisos;
    }

    private String nombreBak(String ruta) {
        return ruta.substring(0, ruta.length() - 4) + "_bak.dat";
    }

    private String nombreAnterior(String ruta) {
        return ruta.substring(0, ruta.length() - 4) + "_anterior.dat";
    }

    // Copia el archivo actual a _bak.dat (solo si se puede leer bien) y escribe los datos nuevos.
    private void escribir(String ruta, Object datos) {
        if (new File(ruta).exists() && esValido(ruta)) {
            copiar(ruta, nombreBak(ruta));
        }
        ObjectOutputStream salida = null;
        try {
            salida = new ObjectOutputStream(new FileOutputStream(ruta));
            salida.writeObject(datos);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar " + ruta + ".");
        } finally {
            cerrar(salida);
        }
    }

    // Devuelve null si el archivo no existe; si esta danado lo recupera desde su _bak.dat.
    private Object leer(String ruta) {
        if (new File(ruta).exists()) {
            try {
                return leerObjeto(ruta);
            } catch (Exception e) {
                avisos.add("El archivo " + ruta + " estaba danado.");
            }
        }
        String bak = nombreBak(ruta);
        if (new File(bak).exists()) {
            try {
                Object datos = leerObjeto(bak);
                copiar(bak, ruta);
                avisos.add("Se recupero " + ruta + " desde " + bak + ".");
                return datos;
            } catch (Exception e) {
                avisos.add("Tampoco se pudo leer " + bak + ".");
            }
        }
        return null;
    }

    private Object leerObjeto(String ruta) throws IOException, ClassNotFoundException {
        ObjectInputStream entrada = null;
        try {
            entrada = new ObjectInputStream(new FileInputStream(ruta));
            return entrada.readObject();
        } finally {
            cerrar(entrada);
        }
    }

    // Verifica que el archivo se pueda leer completo.
    private boolean esValido(String ruta) {
        try {
            leerObjeto(ruta);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Copia el archivo principal; si esta danado copia su _bak.dat.
    private void copiarMejor(String ruta, String destino) {
        if (new File(ruta).exists() && esValido(ruta)) {
            copiar(ruta, destino);
        } else if (new File(nombreBak(ruta)).exists() && esValido(nombreBak(ruta))) {
            copiar(nombreBak(ruta), destino);
        }
    }

    private void copiar(String origen, String destino) {
        FileInputStream entrada = null;
        FileOutputStream salida = null;
        try {
            entrada = new FileInputStream(origen);
            salida = new FileOutputStream(destino);
            byte[] buffer = new byte[4096];
            int leidos = entrada.read(buffer);
            while (leidos != -1) {
                salida.write(buffer, 0, leidos);
                leidos = entrada.read(buffer);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo copiar " + origen + ".");
        } finally {
            cerrar(entrada);
            cerrar(salida);
        }
    }

    private void cerrar(Closeable flujo) {
        if (flujo == null) return;
        try {
            flujo.close();
        } catch (IOException e) {
            // no hay nada mas que hacer
        }
    }
}
