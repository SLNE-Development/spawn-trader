package dev.slne.spawn.trader.listener

import dev.slne.spawn.trader.service.traderVisibilityService
import dev.slne.spawn.trader.task.TimeTask
import dev.slne.spawn.trader.util.isTraderClock
import dev.slne.surf.core.api.SurfCoreApi
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerInteractEvent

object TraderClockInteractListener : Listener {
    @EventHandler
    fun onInteract(event: PlayerInteractEvent) {
        val player = event.player
        val heldItem = player.inventory.itemInMainHand

        if (!heldItem.isTraderClock()) {
            return
        }

        val isVisible = traderVisibilityService.visible

        if (isVisible) {
            val fullTime = TimeTask.world.fullTime
            val currentDay = (fullTime / 24000).toInt()
            val dayStartTick = currentDay * 24000L
            val dayEndTick = dayStartTick + 24000L

            val remainingTicks = dayEndTick - fullTime
            val remainingSeconds = remainingTicks / 20
            val remainingMinutes = remainingSeconds / 60
            val remainingHours = remainingMinutes / 60
            val minutesPart = remainingMinutes % 60

            SurfCoreApi.sendTranslated(
                player, "spawn-trader.clock.visible",
                "hours" to remainingHours,
                "minutes" to minutesPart,
            )
        } else {
            val fullTime = TimeTask.world.fullTime
            val currentDay = (fullTime / 24000).toInt()
            val nextVisibleDay = ((currentDay / 10) + 1) * 10
            val nextVisibleTick = nextVisibleDay * 24000L

            val remainingTicks = nextVisibleTick - fullTime
            val realSeconds = remainingTicks / 20
            val realMinutes = realSeconds / 60
            val realHours = realMinutes / 60
            val minutesPart = realMinutes % 60

            SurfCoreApi.sendTranslated(
                player, "spawn-trader.clock.hidden",
                "days" to nextVisibleDay - currentDay,
                "hours" to realHours,
                "minutes" to minutesPart,
            )
        }
    }
}