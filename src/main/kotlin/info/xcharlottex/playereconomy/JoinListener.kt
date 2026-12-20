package info.xcharlottex.playereconomy

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

/** Gives new players their starting money, and keeps names up to date. */
internal class JoinListener(private val plugin: PlayerEconomy) : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val player = event.player
        plugin.ledger().create(player.uniqueId, player.name, plugin.settings().startingBalance())
    }
}
