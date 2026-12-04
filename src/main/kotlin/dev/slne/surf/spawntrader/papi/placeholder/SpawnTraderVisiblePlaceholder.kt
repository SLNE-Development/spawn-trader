package dev.slne.surf.spawntrader.papi.placeholder

import dev.slne.surf.spawntrader.service.traderVisibilityService
import dev.slne.surf.api.paper.hook.papi.expansion.PapiPlaceholder
import org.bukkit.OfflinePlayer

object SpawnTraderVisiblePlaceholder : PapiPlaceholder(
    "isVisible",
) {
    override fun parse(player: OfflinePlayer, args: List<String>): String =
        traderVisibilityService.visible.toString()
}