package info.xcharlottex.playereconomy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Every player's balance. Other plugins can call in from any thread, so it all locks. */
final class Ledger {

    record Entry(UUID id, String name, double balance) {
    }

    record Result(boolean ok, double balance, String error) {
        static Result ok(double balance) {
            return new Result(true, balance, null);
        }

        static Result fail(double balance, String error) {
            return new Result(false, balance, error);
        }
    }

    private static final class Account {
        String name;
        double balance;

        Account(String name, double balance) {
            this.name = name;
            this.balance = balance;
        }
    }

    private final Map<UUID, Account> accounts = new HashMap<>();
    private int decimals = 2;
    private double max;
    private boolean dirty;

    synchronized void limits(int decimals, double max) {
        this.decimals = decimals;
        this.max = max;
    }

    synchronized boolean exists(UUID id) {
        return accounts.containsKey(id);
    }

    /** Makes an account if there isn't one. True if it was new. */
    synchronized boolean create(UUID id, String name, double start) {
        Account a = accounts.get(id);
        if (a != null) {
            if (name != null && !name.equals(a.name)) {
                a.name = name;
                dirty = true;
            }
            return false;
        }
        accounts.put(id, new Account(name == null ? "Unknown" : name, round(start)));
        dirty = true;
        return true;
    }

    /** Used when loading, puts the saved balance back as it was. */
    synchronized void load(UUID id, String name, double balance) {
        accounts.put(id, new Account(name, balance));
    }

    synchronized double balance(UUID id) {
        Account a = accounts.get(id);
        return a == null ? 0 : a.balance;
    }

    synchronized String name(UUID id) {
        Account a = accounts.get(id);
        return a == null ? null : a.name;
    }

    synchronized UUID findByName(String name) {
        for (Map.Entry<UUID, Account> e : accounts.entrySet()) {
            if (e.getValue().name.equalsIgnoreCase(name)) return e.getKey();
        }
        return null;
    }

    synchronized Result deposit(UUID id, double amount) {
        Account a = accounts.get(id);
        if (a == null) return Result.fail(0, "no-account");
        if (amount < 0) return Result.fail(a.balance, "negative");
        double next = round(a.balance + amount);
        if (max > 0 && next > max) return Result.fail(a.balance, "too-much");
        a.balance = next;
        dirty = true;
        return Result.ok(next);
    }

    synchronized Result withdraw(UUID id, double amount) {
        Account a = accounts.get(id);
        if (a == null) return Result.fail(0, "no-account");
        if (amount < 0) return Result.fail(a.balance, "negative");
        if (round(amount) > a.balance) return Result.fail(a.balance, "not-enough");
        a.balance = round(a.balance - amount);
        dirty = true;
        return Result.ok(a.balance);
    }

    synchronized Result set(UUID id, double amount) {
        Account a = accounts.get(id);
        if (a == null) return Result.fail(0, "no-account");
        if (amount < 0) return Result.fail(a.balance, "negative");
        if (max > 0 && amount > max) return Result.fail(a.balance, "too-much");
        a.balance = round(amount);
        dirty = true;
        return Result.ok(a.balance);
    }

    /** All or nothing, so money never goes missing halfway. */
    synchronized Result transfer(UUID from, UUID to, double amount) {
        Account a = accounts.get(from);
        Account b = accounts.get(to);
        if (a == null || b == null) return Result.fail(a == null ? 0 : a.balance, "no-account");
        if (amount <= 0) return Result.fail(a.balance, "negative");
        if (round(amount) > a.balance) return Result.fail(a.balance, "not-enough");
        if (max > 0 && round(b.balance + amount) > max) return Result.fail(a.balance, "too-much");
        a.balance = round(a.balance - amount);
        b.balance = round(b.balance + amount);
        dirty = true;
        return Result.ok(a.balance);
    }

    /** Richest first. */
    synchronized List<Entry> top() {
        List<Entry> list = snapshot();
        list.sort(Comparator.comparingDouble(Entry::balance).reversed()
                .thenComparing(Entry::name, String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    synchronized List<Entry> snapshot() {
        List<Entry> list = new ArrayList<>();
        accounts.forEach((id, a) -> list.add(new Entry(id, a.name, a.balance)));
        return list;
    }

    synchronized double total() {
        return round(accounts.values().stream().mapToDouble(a -> a.balance).sum());
    }

    /** True if something changed since the last call. */
    synchronized boolean takeDirty() {
        boolean was = dirty;
        dirty = false;
        return was;
    }

    synchronized void markDirty() {
        dirty = true;
    }

    private double round(double amount) {
        return Amounts.round(amount, decimals);
    }
}
