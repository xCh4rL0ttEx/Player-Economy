package info.xcharlottex.playereconomy;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LedgerTest {

    private final UUID steve = UUID.randomUUID();
    private final UUID alex = UUID.randomUUID();

    private Ledger ledger() {
        Ledger ledger = new Ledger();
        ledger.create(steve, "Steve", 100);
        ledger.create(alex, "Alex", 50);
        return ledger;
    }

    @Test
    void startingBalanceOnlyOnce() {
        Ledger ledger = ledger();
        assertFalse(ledger.create(steve, "Steve", 9999));
        assertEquals(100, ledger.balance(steve));
    }

    @Test
    void cantGoBelowZero() {
        Ledger ledger = ledger();
        Ledger.Result result = ledger.withdraw(alex, 60);
        assertFalse(result.ok());
        assertEquals("not-enough", result.error());
        assertEquals(50, ledger.balance(alex));
        assertTrue(ledger.withdraw(alex, 50).ok());
        assertEquals(0, ledger.balance(alex));
    }

    @Test
    void transferIsAllOrNothing() {
        Ledger ledger = ledger();
        assertTrue(ledger.transfer(steve, alex, 25.5).ok());
        assertEquals(74.5, ledger.balance(steve));
        assertEquals(75.5, ledger.balance(alex));
        assertFalse(ledger.transfer(steve, alex, 1000).ok());
        assertEquals(150, ledger.total());
    }

    @Test
    void maxBalance() {
        Ledger ledger = ledger();
        ledger.limits(2, 120);
        assertEquals("too-much", ledger.deposit(steve, 21).error());
        assertFalse(ledger.transfer(alex, steve, 21).ok());
        assertEquals(50, ledger.balance(alex));
        assertTrue(ledger.deposit(steve, 20).ok());
    }

    @Test
    void negativeAmountsRefused() {
        Ledger ledger = ledger();
        assertFalse(ledger.deposit(steve, -5).ok());
        assertFalse(ledger.withdraw(steve, -5).ok());
        assertFalse(ledger.transfer(steve, alex, -5).ok());
        assertEquals(100, ledger.balance(steve));
    }

    @Test
    void richestFirstAndNames() {
        Ledger ledger = ledger();
        assertEquals("Steve", ledger.top().get(0).name());
        assertEquals(alex, ledger.findByName("ALEX"));
        ledger.create(alex, "Alex2", 0);
        assertEquals(alex, ledger.findByName("alex2"));
    }

    @Test
    void dirtyOnlyAfterChanges() {
        Ledger ledger = ledger();
        assertTrue(ledger.takeDirty());
        assertFalse(ledger.takeDirty());
        ledger.deposit(steve, 1);
        assertTrue(ledger.takeDirty());
    }
}
