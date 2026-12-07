public class ValidadorFormatos {
    // DNI: exactamente 8 digitos.
    public static boolean validarDocumento(String doc) {
        return soloDigitos(doc, 8);
    }

    // RUC: exactamente 11 digitos.
    public static boolean validarRuc(String ruc) {
        return soloDigitos(ruc, 11);
    }

    private static boolean soloDigitos(String texto, int cantidad) {
        if (texto == null || texto.length() != cantidad) return false;
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) return false;
        }
        return true;
    }

    // Prepara un texto para ponerlo dentro de HTML: escapa & < > " y pasa los acentos a codigos (&#233;).
    public static String escaparHtml(String texto) {
        if (texto == null) return "";
        String salida = "";
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '&') salida += "&amp;";
            else if (c == '<') salida += "&lt;";
            else if (c == '>') salida += "&gt;";
            else if (c == '"') salida += "&quot;";
            else if (c > 127) salida += "&#" + (int) c + ";";
            else salida += c;
        }
        return salida;
    }

    // Redondea un monto a 2 decimales.
    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    // Fecha valida en formato dd/MM/yyyy.
    public static boolean validarFecha(String fecha) {
        if (fecha == null || fecha.length() != 10) return false;
        if (fecha.charAt(2) != '/' || fecha.charAt(5) != '/') return false;
        String dd = fecha.substring(0, 2);
        String mm = fecha.substring(3, 5);
        String aaaa = fecha.substring(6, 10);
        if (!soloDigitos(dd, 2) || !soloDigitos(mm, 2) || !soloDigitos(aaaa, 4)) return false;
        int dia = Integer.parseInt(dd);
        int mes = Integer.parseInt(mm);
        int anio = Integer.parseInt(aaaa);
        if (mes < 1 || mes > 12 || dia < 1) return false;
        int[] diasDelMes = {31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        boolean bisiesto = (anio % 4 == 0 && anio % 100 != 0) || anio % 400 == 0;
        int maximo = diasDelMes[mes - 1];
        if (mes == 2 && bisiesto) maximo = 29;
        return dia <= maximo;
    }

    // Convierte dd/MM/yyyy en un numero aaaammdd para poder comparar fechas.
    private static int fechaANumero(String fecha) {
        int dia = Integer.parseInt(fecha.substring(0, 2));
        int mes = Integer.parseInt(fecha.substring(3, 5));
        int anio = Integer.parseInt(fecha.substring(6, 10));
        return anio * 10000 + mes * 100 + dia;
    }

    // Negativo si a es anterior a b, 0 si son iguales, positivo si a es posterior.
    public static int compararFechas(String a, String b) {
        return fechaANumero(a) - fechaANumero(b);
    }

    // Fecha de hoy en formato dd/MM/yyyy calculada a partir de System.currentTimeMillis() (hora Peru UTC-5).
    public static String hoy() {
        long msPeru = System.currentTimeMillis() - 5L * 3600L * 1000L;
        long diasTotales = msPeru / 86400000L;
        long z = diasTotales + 719468L;
        long era = (z >= 0 ? z : z - 146096L) / 146097L;
        long doe = z - era * 146097L;
        long yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L;
        long y = yoe + era * 400L;
        long doy = doe - (365L * yoe + yoe / 4L - yoe / 100L);
        long mp = (5L * doy + 2L) / 153L;
        int dia = (int) (doy - (153L * mp + 2L) / 5L + 1L);
        int mes = (int) (mp + (mp < 10 ? 3 : -9));
        int anio = (int) (y + (mes <= 2 ? 1 : 0));
        String dd = dia < 10 ? "0" + dia : "" + dia;
        String mm = mes < 10 ? "0" + mes : "" + mes;
        return dd + "/" + mm + "/" + anio;
    }

    // Una fecha limite esta vencida si es anterior a hoy.
    public static boolean estaVencida(String fechaLimite) {
        return fechaLimite != null && compararFechas(fechaLimite, hoy()) < 0;
    }
}
