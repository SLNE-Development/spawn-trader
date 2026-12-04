package dev.slne.surf.spawntrader.listener

import dev.slne.surf.spawntrader.gui.spawnTraderView
import dev.slne.surf.spawntrader.schedule.TraderLocation
import dev.slne.surf.spawntrader.service.traderVisibilityService
import dev.slne.surf.api.paper.inventory.framework.open
import dev.slne.surf.npc.api.event.NpcInteractEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

/** A click on a trader NPC opens the trader's shop while the trader is around. */
object NpcInteractListener : Listener {
    @EventHandler
    fun onNpcInteract(event: NpcInteractEvent) {
        if (!event.npc.uniqueName.startsWith(TraderLocation.NPC_NAME_PREFIX)) return
        if (!traderVisibilityService.visible) return

        spawnTraderView.open(event.player)
    }
}
