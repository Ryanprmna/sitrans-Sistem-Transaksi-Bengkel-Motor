package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class tanggalHelper {
    private static final Locale LOCALE_ID = Locale.of("id", "ID");
    private static final DateTimeFormatter FORMAT_LENGKAP =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOCALE_ID);

    private tanggalHelper() { }

    public static String getTanggalHariIni() {
        return LocalDate.now().format(FORMAT_LENGKAP);
    }

    public static String formatTanggal(LocalDate tanggal, String pattern) {
        if (tanggal == null) {
            return "";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern, LOCALE_ID);
        return tanggal.format(formatter);
    }
}
