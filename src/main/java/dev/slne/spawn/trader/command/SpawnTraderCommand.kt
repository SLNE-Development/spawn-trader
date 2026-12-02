package dev.slne.spawn.trader.command

import com.github.shynixn.mccoroutine.folia.globalRegionDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.jorel.commandapi.kotlindsl.anyExecutor
import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.literalArgument
import dev.slne.spawn.trader.plugin
import dev.slne.spawn.trader.service.traderVisibilityService
import dev.slne.spawn.trader.task.TimeTask
import dev.slne.spawn.trader.util.PermissionRegistry
import dev.slne.surf.core.api.SurfCoreApi

fun spawnTraderCommand() = commandTree("spawnTrader") {
    withPermission(PermissionRegistry.COMMAND)

    literalArgument("status") {
        anyExecutor { sender, _ ->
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
                    sender, "spawn-trader.status.visible",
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
                    sender, "spawn-trader.status.hidden",
                    "days" to nextVisibleDay - currentDay,
                    "hours" to realHours,
                    "minutes" to minutesPart,
                )
            }
        }
    }

    literalArgument("skip") {
        anyExecutor { sender, _ ->
            val world = TimeTask.world
            val fullTime = world.fullTime
            val currentDay = (fullTime / 24000).toInt()

            if (traderVisibilityService.visible) {
                val nextDayStart = ((currentDay + 1) * 24000L)

                plugin.launch(plugin.globalRegionDispatcher) {
                    world.fullTime = nextDayStart
                }

                SurfCoreApi.sendTranslated(sender, "spawn-trader.skip.day-skipped")
            } else {
                val nextVisibleDay = ((currentDay / 10) + 1) * 10
                val nextVisibleTick = nextVisibleDay * 24000L

                plugin.launch(plugin.globalRegionDispatcher) {
                    world.fullTime = nextVisibleTick
                }


                SurfCoreApi.sendTranslated(sender, "spawn-trader.skip.fast-forwarded")
            }
        }
    }
}