package cl.patitas.ui;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
final class Formato {
    static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private Formato() {}
    static String pesos(int valor) { return "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL")).format(valor); }
}
