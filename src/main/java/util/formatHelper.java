package util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class formatHelper {
    private formatHelper() { }

    public static String angka(BigDecimal nilai) {
        if (nilai == null) {
            return "0";
        }
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.of("id", "ID"));
        return nf.format(nilai);
    }

    public static String rupiah(BigDecimal nilai) {
        return "Rp " + angka(nilai);
    }
}
