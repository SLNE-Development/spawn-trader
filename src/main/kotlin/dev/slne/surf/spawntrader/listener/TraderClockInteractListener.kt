package dev.slne.surf.spawntrader.listener

import dev.slne.surf.spawntrader.schedule.TraderSchedule
import dev.slne.surf.spawntrader.util.isTraderClock
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent

/** A click with the trader's clock tells when the trader appears or leaves. */
object TraderClockInteractListener : Listener {
    @EventHandler
    fun onInteract(event: PlayerInteractEvent) {
        if (!event.player.inventory.itemInMainHand.isTraderClock()) return

        TraderSchedule.sendStatus(event.player, "spawn-trader.clock.visible", "spawn-trader.clock.hidden")
    }
}
