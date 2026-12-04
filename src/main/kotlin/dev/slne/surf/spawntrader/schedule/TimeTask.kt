package dev.slne.surf.spawntrader.schedule

import dev.slne.surf.spawntrader.plugin
import dev.slne.surf.spawntrader.service.traderVisibilityService
import io.papermc.paper.threadedregions.scheduler.ScheduledTask
import org.bukkit.Bukkit
import java.util.concurrent.TimeUnit

/** Checks every few seconds whether a new Minecraft day began and lets the trader appear or leave. */
object TimeTask {
    private var task: ScheduledTask? = null
    private var lastDay = -1

    fun start() {
        task = Bukkit.getAsyncScheduler().runAtFixedRate(plugin, {
            val day = TraderSchedule.currentDay()

            if (day != lastDay) {
                lastDay = day
                traderVisibilityService.onNewDay(day)
            }
        }, 0L, 3L, TimeUnit.SECONDS)
    }

    fun stop() {
        task?.cancel()
        task = null
    }
}
