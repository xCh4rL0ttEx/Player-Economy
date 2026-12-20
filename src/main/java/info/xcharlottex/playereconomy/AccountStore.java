package info.xcharlottex.playereconomy;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;

/** Saves balances to accounts.yml. */
final class AccountStore {

    private final PlayerEconomy plugin;
    private final File file;

    AccountStore(PlayerEconomy plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "accounts.yml");
    }

    void load(Ledger ledger) {
        if (!file.exists()) return;
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection all = yaml.getConfigurationSection("accounts");
        if (all == null) return;
        for (String key : all.getKeys(false)) {
            ConfigurationSection a = all.getConfigurationSection(key);
            UUID id = uuid(key);
            if (a == null || id == null) continue;
            ledger.load(id, a.getString("name", "Unknown"), a.getDouble("balance"));
        }
    }

    /** Only writes if something changed. Safe to run off the main thread. */
    void saveIfChanged(Ledger ledger) {
        if (ledger.takeDirty()) write(ledger.snapshot(), ledger);
    }

    void save(Ledger ledger) {
        ledger.takeDirty();
        write(ledger.snapshot(), ledger);
    }

    private synchronized void write(List<Ledger.Entry> entries, Ledger ledger) {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Ledger.Entry e : entries) {
            yaml.set("accounts." + e.id() + ".name", e.name());
            yaml.set("accounts." + e.id() + ".balance", e.balance());
        }
        try {
            file.getParentFile().mkdirs();
            yaml.save(file);
        } catch (IOException ex) {
            ledger.markDirty();
            plugin.getLogger().log(Level.WARNING, "Couldn't save accounts.yml", ex);
        }
    }

    private static UUID uuid(String text) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
