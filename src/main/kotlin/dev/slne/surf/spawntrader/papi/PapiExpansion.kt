package dev.slne.surf.spawntrader.papi

import dev.slne.surf.spawntrader.papi.placeholder.SpawnTraderVisiblePlaceholder
import dev.slne.surf.api.paper.hook.papi.expansion.PapiExpansion

object PapiExpansion : PapiExpansion(
    identifier = "spawntrader",
    placeholder = listOf(
        SpawnTraderVisiblePlaceholder
    ),
    author = "red"
)