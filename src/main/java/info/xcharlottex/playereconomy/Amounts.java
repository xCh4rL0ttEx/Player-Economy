package info.xcharlottex.playereconomy;

import java.util.Locale;
import java.util.OptionalDouble;
import java.util.regex.Pattern;

/** Reading amounts like 500, 2.5k or 1m, and showing them like $1,250.00. */
final class Amounts {

    private static final Pattern NUMBER = Pattern.compile("\\d+(\\.\\d+)?");

    private Amounts() {
    }

    static OptionalDouble parse(String text, int decimals) {
        if (text == null) return OptionalDouble.empty();
        String s = text.trim().toLowerCase(Locale.ROOT).replace(",", "").replace("$", "");
        if (s.isEmpty()) return OptionalDouble.empty();

        double times = 1;
        char last = s.charAt(s.length() - 1);
        if (last == 'k') times = 1_000;
        else if (last == 'm') times = 1_000_000;
        else if (last == 'b') times = 1_000_000_000;
        if (times != 1) s = s.substring(0, s.length() - 1);

        if (!NUMBER.matcher(s).matches()) return OptionalDouble.empty();
        double amount = round(Double.parseDouble(s) * times, decimals);
        return amount > 0 ? OptionalDouble.of(amount) : OptionalDouble.empty();
    }

    static double round(double amount, int decimals) {
        double scale = Math.pow(10, decimals);
        return Math.round(amount * scale) / scale;
    }

    static String format(double amount, String symbol, int decimals) {
        String number = String.format(Locale.UK, "%,." + decimals + "f", Math.abs(amount));
        return (amount < 0 ? "-" : "") + symbol + number;
    }
}
