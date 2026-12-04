package dev.slne.surf.spawntrader.command

import com.github.shynixn.mccoroutine.folia.globalRegionDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.jorel.commandapi.kotlindsl.anyExecutor
import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.literalArgument
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.spawntrader.permission.SpawnTraderPermissionRegistry
import dev.slne.surf.spawntrader.plugin
import dev.slne.surf.spawntrader.schedule.TraderSchedule
import dev.slne.surf.spawntrader.service.traderVisibilityService

/** `/surfspawntrader status` shows when the trader appears or leaves, `/surfspawntrader skip` jumps there. */
fun spawnTraderCommand() = commandTree("surfspawntrader") {
    withPermission(SpawnTraderPermissionRegistry.COMMAND)

    literalArgument("status") {
        withPermission(SpawnTraderPermissionRegistry.COMMAND_STATUS)

        anyExecutor { sender, _ ->
            TraderSchedule.sendStatus(sender, "spawn-trader.status.visible", "spawn-trader.status.hidden")
        }
    }

    literalArgument("skip") {
        withPermission(SpawnTraderPermissionRegistry.COMMAND_SKIP)

        anyExecutor { sender, _ ->
            val world = TraderSchedule.world
            val currentDay = TraderSchedule.currentDay()
            val visible = traderVisibilityService.visible
            val targetDay = if (visible) currentDay + 1 else TraderSchedule.nextTraderDay(currentDay)

            plugin.launch(plugin.globalRegionDispatcher) {
                world.fullTime = TraderSchedule.startTickOf(targetDay)
            }

            SurfCoreApi.sendTranslated(
                sender,
                if (visible) "spawn-trader.skip.day-skipped" else "spawn-trader.skip.fast-forwarded"
            )
        }
    }
}
