package co.ferreteriamax.inventario.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utilidades para mostrar datos de forma segura en las paginas JSP.
 *
 * @author Yesid Mauricio Rincon Joya
 */
public final class HtmlUtil {

    private static final Locale LOCALE_COLOMBIA = Locale.forLanguageTag("es-CO");

    private HtmlUtil() {
        // Clase utilitaria: no se instancia
    }

    /**
     * Escapa los caracteres especiales de HTML para evitar ataques XSS
     * cuando se imprimen datos ingresados por el usuario.
     */
    public static String escapar(Object valor) {
        if (valor == null) {
            return "";
        }
        String texto = valor.toString();
        StringBuilder resultado = new StringBuilder(texto.length());
        for (char caracter : texto.toCharArray()) {
            switch (caracter) {
                case '<' -> resultado.append("&lt;");
                case '>' -> resultado.append("&gt;");
                case '&' -> resultado.append("&amp;");
                case '"' -> resultado.append("&quot;");
                case '\'' -> resultado.append("&#39;");
                default -> resultado.append(caracter);
            }
        }
        return resultado.toString();
    }

    /** Formatea un valor como pesos colombianos, por ejemplo $ 26.500. */
    public static String formatearPesos(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        NumberFormat formato = NumberFormat.getNumberInstance(LOCALE_COLOMBIA);
        formato.setMaximumFractionDigits(0);
        return "$ " + formato.format(valor);
    }
}
