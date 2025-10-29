package util;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyUtil {
    private static final Locale INDIA = new Locale("en", "IN");
    private static final NumberFormat INR_FORMAT = NumberFormat.getCurrencyInstance(INDIA);

    private CurrencyUtil() {
    }

    public static String formatINR(double amount) {
        return INR_FORMAT.format(amount);
    }
}
