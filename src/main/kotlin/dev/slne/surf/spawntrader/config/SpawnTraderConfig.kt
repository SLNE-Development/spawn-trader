was package dev.slne.surf.spawntrader.config

import dev.slne.surf.api.core.config.SpongeYmlConfigClass
import dev.slne.surf.spawntrader.plugin
import dev.slne.surf.spawntrader.schedule.TraderLocation
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment

/** The plugin's `config.yml`; reloaded with `/surfspawntrader reload`. */
@ConfigSerializable
data class SpawnTraderConfig(
    @Comment("Places a trader NPC stands while the trader is around, one NPC per entry.")
    val locations: List<TraderLocation> = TraderLocation.DEFAULTS,
) {
    companion object : SpongeYmlConfigClass<SpawnTraderConfig>(
        SpawnTraderConfig::class.java,
        plugin.dataPath,
        "config.yml"
    )
}
