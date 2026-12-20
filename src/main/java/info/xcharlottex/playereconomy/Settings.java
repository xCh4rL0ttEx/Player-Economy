package info.xcharlottex.playereconomy;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.Map;

/** Everything read from config.yml. */
record Settings(
        String symbol,
        String singular,
        String plural,
        int decimals,
        double startingBalance,
        double maxBalance,
        double minPay,
        int perPage,
        int saveSeconds,
        Component prefix,
        Map<String, String> messages) {

    private static final MiniMessage MINI = MiniMessage.miniMessage();

    static Settings from(FileConfiguration config) {
        Map<String, String> messages = new HashMap<>();
        ConfigurationSection section = config.getConfigurationSection("messages");
        if (section != null) {
            for (String key : section.getKeys(false)) messages.put(key, section.getString(key, ""));
        }
        return new Settings(
                config.getString("symbol", "$"),
                config.getString("name-singular", "Dollar"),
                config.getString("name-plural", "Dollars"),
                Math.max(0, Math.min(4, config.getInt("decimals", 2))),
                Math.max(0, config.getDouble("starting-balance", 100)),
                Math.max(0, config.getDouble("max-balance", 0)),
                Math.max(0, config.getDouble("min-pay", 1)),
                Math.max(1, config.getInt("baltop-per-page", 10)),
                Math.max(10, config.getInt("save-seconds", 60)),
                MINI.deserialize(config.getString("prefix", "[Economy]")),
                Map.copyOf(messages));
    }

    String format(double amount) {
        return Amounts.format(amount, symbol, decimals);
    }

    Component message(String key, TagResolver... tags) {
        return MINI.deserialize(messages.getOrDefault(key, key), tags);
    }
}
