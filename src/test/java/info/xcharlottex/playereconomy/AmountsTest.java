package info.xcharlottex.playereconomy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AmountsTest {

    @Test
    void readsShortAmounts() {
        assertEquals(500, Amounts.parse("500", 2).getAsDouble());
        assertEquals(2500, Amounts.parse("2.5k", 2).getAsDouble());
        assertEquals(1_000_000, Amounts.parse("1m", 2).getAsDouble());
        assertEquals(1000, Amounts.parse("$1,000", 2).getAsDouble());
        assertEquals(10, Amounts.parse("10.4", 0).getAsDouble());
    }

    @Test
    void rejectsBadAmounts() {
        for (String bad : new String[] {"", "abc", "-5", "0", "0.001", "NaN", "Infinity", "1e9", "k"}) {
            assertTrue(Amounts.parse(bad, 2).isEmpty(), bad);
        }
    }

    @Test
    void formats() {
        assertEquals("$1,250.00", Amounts.format(1250, "$", 2));
        assertEquals("£7", Amounts.format(7, "£", 0));
        assertEquals("-$3.50", Amounts.format(-3.5, "$", 2));
    }
}
