import java.util.ArrayList;

// Clase de utilidad: ordenamientos (burbuja, seleccion, insercion) y busqueda binaria sobre ArrayList<Persona>.
// Todos los metodos son static, tal como se desarrolla en los Capitulos 1 y 2.
public class Ordenador {

    // Burbuja por nombre: en cada pasada el mayor de la parte sin ordenar llega al final.
    public static void burbujaPorNombre(ArrayList<Persona> lista) {
        for (int pasada = 1; pasada < lista.size(); pasada++) {
            for (int i = 0; i < lista.size() - pasada; i++) {
                if (lista.get(i).getNombres().compareToIgnoreCase(lista.get(i + 1).getNombres()) > 0) {
                    intercambiar(lista, i, i + 1);
                }
            }
        }
    }

    // Insercion por documento: toma cada elemento y lo ubica en su lugar en la parte ordenada.
    public static void insercionPorDocumento(ArrayList<Persona> lista) {
        for (int i = 1; i < lista.size(); i++) {
            Persona actual = lista.get(i);
            int j = i - 1;
            while (j >= 0 && lista.get(j).getNroDoc().compareTo(actual.getNroDoc()) > 0) {
                lista.set(j + 1, lista.get(j));
                j--;
            }
            lista.set(j + 1, actual);
        }
    }

    // Seleccion por tipo (y nombre dentro del mismo tipo): busca el menor y lo coloca en su posicion.
    public static void seleccionPorTipo(ArrayList<Persona> lista) {
        for (int i = 0; i < lista.size() - 1; i++) {
            int menor = i;
            for (int j = i + 1; j < lista.size(); j++) {
                if (compararTipoYNombre(lista.get(j), lista.get(menor)) < 0) menor = j;
            }
            if (menor != i) intercambiar(lista, i, menor);
        }
    }

    private static int compararTipoYNombre(Persona a, Persona b) {
        int porTipo = a.getTipo().compareTo(b.getTipo());
        if (porTipo != 0) return porTipo;
        return a.getNombres().compareToIgnoreCase(b.getNombres());
    }

    // Busqueda binaria por documento. La lista tiene que estar ordenada por documento.
    // Devuelve la posicion o -1 si no esta.
    public static int busquedaBinaria(ArrayList<Persona> lista, String documento) {
        int bajo = 0;
        int alto = lista.size() - 1;
        while (bajo <= alto) {
            int medio = (bajo + alto) / 2;
            int comparacion = documento.compareTo(lista.get(medio).getNroDoc());
            if (comparacion == 0) return medio;
            if (comparacion < 0) {
                alto = medio - 1;
            } else {
                bajo = medio + 1;
            }
        }
        return -1;
    }

    private static void intercambiar(ArrayList<Persona> lista, int a, int b) {
        Persona auxiliar = lista.get(a);
        lista.set(a, lista.get(b));
        lista.set(b, auxiliar);
    }
}
