package info.xcharlottex.playereconomy

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder.unparsed
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabExecutor
import org.bukkit.entity.Player
import java.util.UUID

/** /balance, /pay, /baltop and /eco. */
internal class EconomyCommands(private val plugin: PlayerEconomy) : TabExecutor {

    private val ecoActions = listOf("give", "take", "set", "reset", "reload")

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        when (command.name.lowercase()) {
            "balance" -> balance(sender, args.getOrNull(0))
            "pay" -> if (args.size == 2) pay(sender, args[0], args[1]) else return false
            "baltop" -> baltop(sender, args.getOrNull(0)?.toIntOrNull() ?: 1)
            "eco" -> return eco(sender, args)
        }
        return true
    }

    private fun balance(sender: CommandSender, name: String?) {
        val settings = plugin.settings()
        if (name == null) {
            if (sender !is Player) return say(sender, "players-only")
            plugin.ledger().create(sender.uniqueId, sender.name, settings.startingBalance())
            return say(sender, "balance", unparsed("amount", settings.format(plugin.ledger().balance(sender.uniqueId))))
        }
        if (!sender.hasPermission("economy.balance.others")) return say(sender, "no-permission")
        val id = find(name) ?: return say(sender, "no-player", unparsed("player", name))
        say(sender, "balance-other",
            unparsed("player", plugin.ledger().name(id) ?: name),
            unparsed("amount", settings.format(plugin.ledger().balance(id))))
    }

    private fun pay(sender: CommandSender, name: String, amountText: String) {
        val settings = plugin.settings()
        val ledger = plugin.ledger()
        if (sender !is Player) return say(sender, "players-only")
        val to = find(name) ?: return say(sender, "no-player", unparsed("player", name))
        if (to == sender.uniqueId) return say(sender, "self")
        val amount = amount(sender, amountText) ?: return
        if (amount < settings.minPay()) return say(sender, "too-low", unparsed("amount", settings.format(settings.minPay())))

        ledger.create(sender.uniqueId, sender.name, settings.startingBalance())
        val toName = ledger.name(to) ?: name
        val result = ledger.transfer(sender.uniqueId, to, amount)
        if (!result.ok()) {
            return when (result.error()) {
                "not-enough" -> say(sender, "not-enough", unparsed("amount", settings.format(amount)))
                "too-much" -> say(sender, "too-much", unparsed("player", toName))
                else -> say(sender, "no-player", unparsed("player", name))
            }
        }
        say(sender, "paid", unparsed("player", toName), unparsed("amount", settings.format(amount)))
        Bukkit.getPlayer(to)?.let { say(it, "received", unparsed("player", sender.name), unparsed("amount", settings.format(amount))) }
    }

    private fun baltop(sender: CommandSender, wanted: Int) {
        val settings = plugin.settings()
        val top = plugin.ledger().top().filter { it.balance() > 0 }
        if (top.isEmpty()) return say(sender, "baltop-none")
        val per = settings.perPage()
        val pages = (top.size + per - 1) / per
        val page = wanted.coerceIn(1, pages)
        say(sender, "baltop-header", unparsed("page", page.toString()), unparsed("pages", pages.toString()))
        top.drop((page - 1) * per).take(per).forEachIndexed { i, entry ->
            say(sender, "baltop-line",
                unparsed("place", ((page - 1) * per + i + 1).toString()),
                unparsed("player", entry.name()),
                unparsed("amount", settings.format(entry.balance())))
        }
        say(sender, "baltop-total", unparsed("amount", settings.format(plugin.ledger().total())))
    }

    private fun eco(sender: CommandSender, args: Array<out String>): Boolean {
        if (!sender.hasPermission("economy.admin")) {
            say(sender, "no-permission")
            return true
        }
        val action = args.firstOrNull()?.lowercase() ?: return false
        if (action == "reload") {
            plugin.load()
            say(sender, "reloaded")
            return true
        }
        if (action !in ecoActions) return false
        if (args.size != if (action == "reset") 2 else 3) return false

        val settings = plugin.settings()
        val ledger = plugin.ledger()
        val name = args[1]
        val id = find(name, create = true) ?: run {
            say(sender, "no-player", unparsed("player", name))
            return true
        }
        val amount = if (action == "reset") settings.startingBalance() else amount(sender, args[2]) ?: return true
        val result = when (action) {
            "give" -> ledger.deposit(id, amount)
            "take" -> ledger.withdraw(id, amount)
            else -> ledger.set(id, amount)
        }
        val who = ledger.name(id) ?: name
        val tags = arrayOf<TagResolver>(
            unparsed("player", who),
            unparsed("amount", settings.format(amount)),
            unparsed("balance", settings.format(result.balance()))
        )
        when {
            !result.ok() && result.error() == "too-much" -> say(sender, "too-much", *tags)
            !result.ok() -> say(sender, "they-dont-have", *tags)
            action == "give" -> say(sender, "given", *tags)
            action == "take" -> say(sender, "taken", *tags)
            else -> say(sender, "set", *tags)
        }
        return true
    }

    private fun amount(sender: CommandSender, text: String): Double? {
        val parsed = Amounts.parse(text, plugin.settings().decimals())
        if (parsed.isEmpty) {
            say(sender, "bad-amount")
            return null
        }
        return parsed.asDouble
    }

    /** Online players first, then anyone with an account. Admins can make one for someone who has played before. */
    private fun find(name: String, create: Boolean = false): UUID? {
        val ledger = plugin.ledger()
        Bukkit.getPlayerExact(name)?.let {
            ledger.create(it.uniqueId, it.name, plugin.settings().startingBalance())
            return it.uniqueId
        }
        ledger.findByName(name)?.let { return it }
        if (!create) return null
        val offline = Bukkit.getOfflinePlayerIfCached(name) ?: return null
        if (!offline.hasPlayedBefore()) return null
        ledger.create(offline.uniqueId, offline.name ?: name, plugin.settings().startingBalance())
        return offline.uniqueId
    }

    private fun say(to: CommandSender, key: String, vararg tags: TagResolver) {
        plugin.tell(to, plugin.settings().message(key, *tags))
    }

    override fun onTabComplete(sender: CommandSender, command: Command, label: String, args: Array<out String>): List<String> {
        val players = { Bukkit.getOnlinePlayers().filter { it != sender }.map { it.name } }
        val options = when (command.name.lowercase()) {
            "balance" -> if (args.size == 1) players() else emptyList()
            "pay" -> when (args.size) {
                1 -> players()
                2 -> listOf("100", "500", "1k")
                else -> emptyList()
            }
            "eco" -> when (args.size) {
                1 -> ecoActions
                2 -> if (args[0].lowercase() != "reload") Bukkit.getOnlinePlayers().map { it.name } else emptyList()
                3 -> if (args[0].lowercase() in listOf("give", "take", "set")) listOf("100", "1k", "10k") else emptyList()
                else -> emptyList()
            }
            else -> emptyList()
        }
        val typed = args.lastOrNull()?.lowercase() ?: ""
        return options.filter { it.lowercase().startsWith(typed) }
    }
}
