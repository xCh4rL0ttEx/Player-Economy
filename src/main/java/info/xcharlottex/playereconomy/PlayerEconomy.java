package info.xcharlottex.playereconomy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class PlayerEconomy extends JavaPlugin {

    private final Ledger ledger = new Ledger();
    private Settings settings;
    private AccountStore store;
    private BukkitTask autosave;

    @Override
    public void onEnable() {
        store = new AccountStore(this);
        load();
        store.load(ledger);
        getServer().getServicesManager().register(Economy.class, new VaultHook(this), this, ServicePriority.High);

        EconomyCommands commands = new EconomyCommands(this);
        for (String name : new String[] {"balance", "pay", "baltop", "eco"}) {
            PluginCommand command = getCommand(name);
            if (command != null) command.setExecutor(commands);
        }
        getServer().getPluginManager().registerEvents(new JoinListener(this), this);
        getLogger().info("Running with " + ledger.snapshot().size() + " accounts.");
    }

    @Override
    public void onDisable() {
        if (autosave != null) autosave.cancel();
        if (store != null) store.save(ledger);
        getServer().getServicesManager().unregisterAll(this);
    }

    void load() {
        saveDefaultConfig();
        reloadConfig();
        // adds settings from newer versions to an older config.yml
        getConfig().options().copyDefaults(true);
        saveConfig();
        settings = Settings.from(getConfig());
        ledger.limits(settings.decimals(), settings.maxBalance());

        if (autosave != null) autosave.cancel();
        long ticks = settings.saveSeconds() * 20L;
        autosave = getServer().getScheduler().runTaskTimerAsynchronously(this, () -> store.saveIfChanged(ledger), ticks, ticks);
    }

    Settings settings() {
        return settings;
    }

    Ledger ledger() {
        return ledger;
    }

    void tell(CommandSender to, Component message) {
        to.sendMessage(Component.textOfChildren(settings.prefix(), Component.space(), message).colorIfAbsent(NamedTextColor.GRAY));
    }
}
