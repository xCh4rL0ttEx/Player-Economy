package info.xcharlottex.playereconomy;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.util.List;
import java.util.UUID;

/** Lets other plugins use our money through Vault. No banks, and the same money in every world. */
@SuppressWarnings("deprecation")
final class VaultHook implements Economy {

    private final PlayerEconomy plugin;

    VaultHook(PlayerEconomy plugin) {
        this.plugin = plugin;
    }

    private Ledger ledger() {
        return plugin.ledger();
    }

    /** Makes sure the player has an account, then gives their id. */
    private UUID account(OfflinePlayer player) {
        ledger().create(player.getUniqueId(), player.getName(), plugin.settings().startingBalance());
        return player.getUniqueId();
    }

    private UUID byName(String name) {
        UUID id = ledger().findByName(name);
        if (id != null) return id;
        OfflinePlayer player = Bukkit.getOfflinePlayerIfCached(name);
        return player == null ? null : account(player);
    }

    private EconomyResponse response(double amount, Ledger.Result result) {
        if (result.ok()) return new EconomyResponse(amount, result.balance(), ResponseType.SUCCESS, null);
        String why = switch (result.error()) {
            case "not-enough" -> "Not enough money";
            case "too-much" -> "Over the max balance";
            case "negative" -> "Amount can't be negative";
            default -> "No account";
        };
        return new EconomyResponse(amount, result.balance(), ResponseType.FAILURE, why);
    }

    private EconomyResponse noBanks() {
        return new EconomyResponse(0, 0, ResponseType.NOT_IMPLEMENTED, "PlayerEconomy doesn't have banks");
    }

    @Override public boolean isEnabled() { return plugin.isEnabled(); }
    @Override public String getName() { return "PlayerEconomy"; }
    @Override public boolean hasBankSupport() { return false; }
    @Override public int fractionalDigits() { return plugin.settings().decimals(); }
    @Override public String format(double amount) { return plugin.settings().format(amount); }
    @Override public String currencyNamePlural() { return plugin.settings().plural(); }
    @Override public String currencyNameSingular() { return plugin.settings().singular(); }

    @Override public boolean hasAccount(OfflinePlayer player) { return ledger().exists(player.getUniqueId()); }
    @Override public boolean hasAccount(OfflinePlayer player, String world) { return hasAccount(player); }
    @Override public boolean hasAccount(String name) { return ledger().findByName(name) != null; }
    @Override public boolean hasAccount(String name, String world) { return hasAccount(name); }

    @Override public double getBalance(OfflinePlayer player) { return ledger().balance(account(player)); }
    @Override public double getBalance(OfflinePlayer player, String world) { return getBalance(player); }
    @Override public double getBalance(String name) {
        UUID id = byName(name);
        return id == null ? 0 : ledger().balance(id);
    }
    @Override public double getBalance(String name, String world) { return getBalance(name); }

    @Override public boolean has(OfflinePlayer player, double amount) { return getBalance(player) >= amount; }
    @Override public boolean has(OfflinePlayer player, String world, double amount) { return has(player, amount); }
    @Override public boolean has(String name, double amount) { return getBalance(name) >= amount; }
    @Override public boolean has(String name, String world, double amount) { return has(name, amount); }

    @Override public EconomyResponse withdrawPlayer(OfflinePlayer player, double amount) {
        return response(amount, ledger().withdraw(account(player), amount));
    }
    @Override public EconomyResponse withdrawPlayer(OfflinePlayer player, String world, double amount) { return withdrawPlayer(player, amount); }
    @Override public EconomyResponse withdrawPlayer(String name, double amount) {
        UUID id = byName(name);
        return id == null ? response(amount, Ledger.Result.fail(0, "no-account")) : response(amount, ledger().withdraw(id, amount));
    }
    @Override public EconomyResponse withdrawPlayer(String name, String world, double amount) { return withdrawPlayer(name, amount); }

    @Override public EconomyResponse depositPlayer(OfflinePlayer player, double amount) {
        return response(amount, ledger().deposit(account(player), amount));
    }
    @Override public EconomyResponse depositPlayer(OfflinePlayer player, String world, double amount) { return depositPlayer(player, amount); }
    @Override public EconomyResponse depositPlayer(String name, double amount) {
        UUID id = byName(name);
        return id == null ? response(amount, Ledger.Result.fail(0, "no-account")) : response(amount, ledger().deposit(id, amount));
    }
    @Override public EconomyResponse depositPlayer(String name, String world, double amount) { return depositPlayer(name, amount); }

    @Override public boolean createPlayerAccount(OfflinePlayer player) {
        return ledger().create(player.getUniqueId(), player.getName(), plugin.settings().startingBalance());
    }
    @Override public boolean createPlayerAccount(OfflinePlayer player, String world) { return createPlayerAccount(player); }
    @Override public boolean createPlayerAccount(String name) {
        OfflinePlayer player = Bukkit.getOfflinePlayerIfCached(name);
        return player != null && createPlayerAccount(player);
    }
    @Override public boolean createPlayerAccount(String name, String world) { return createPlayerAccount(name); }

    @Override public EconomyResponse createBank(String name, String player) { return noBanks(); }
    @Override public EconomyResponse createBank(String name, OfflinePlayer player) { return noBanks(); }
    @Override public EconomyResponse deleteBank(String name) { return noBanks(); }
    @Override public EconomyResponse bankBalance(String name) { return noBanks(); }
    @Override public EconomyResponse bankHas(String name, double amount) { return noBanks(); }
    @Override public EconomyResponse bankWithdraw(String name, double amount) { return noBanks(); }
    @Override public EconomyResponse bankDeposit(String name, double amount) { return noBanks(); }
    @Override public EconomyResponse isBankOwner(String name, String player) { return noBanks(); }
    @Override public EconomyResponse isBankOwner(String name, OfflinePlayer player) { return noBanks(); }
    @Override public EconomyResponse isBankMember(String name, String player) { return noBanks(); }
    @Override public EconomyResponse isBankMember(String name, OfflinePlayer player) { return noBanks(); }
    @Override public List<String> getBanks() { return List.of(); }
}
