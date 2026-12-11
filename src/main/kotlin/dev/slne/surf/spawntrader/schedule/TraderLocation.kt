package dev.slne.surf.spawntrader.schedule

import org.bukkit.Location
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import org.spongepowered.configurate.objectmapping.meta.Comment

/**
 * A place a trader NPC stands while the trader is around, one NPC per entry of
 * [SpawnTraderConfig.locations][dev.slne.surf.spawntrader.config.SpawnTraderConfig.locations].
 */
@ConfigSerializable
data class TraderLocation(
    @Comment("Unique name of this location; the NPC is called spawn_trader_<name>.")
    val name: String = "",
    @Comment("Dimension the location lies in: OVERWORLD, NETHER or END.")
    val dimension: TraderDimension = TraderDimension.OVERWORLD,
    val x: Double = 0.0,
    val y: Double = 0.0,
    val z: Double = 0.0,
    val yaw: Float = 0f,
    val pitch: Float = 0f,
) {
    /** The unique name of the NPC standing here. */
    val npcName: String get() = "$NPC_NAME_PREFIX${name.lowercase()}"

    /** This location in its dimension's world, or `null` if that world is not loaded. */
    fun toLocation(): Location? = dimension.world()?.let { Location(it, x, y, z, yaw, pitch) }

    companion object {
        /** Prefix of the unique names of all trader NPCs. */
        const val NPC_NAME_PREFIX = "spawn_trader_"

        /** The locations written to a new config file. */
        val DEFAULTS = listOf(
            TraderLocation("central", TraderDimension.OVERWORLD, 14.5, 73.0, 15.5, 140f),
            TraderLocation("north", TraderDimension.OVERWORLD, -14.5, 75.0, -24993.5, -130f),
            TraderLocation("north_east", TraderDimension.OVERWORLD, 25008.5, 81.0, -25001.5, 90f),
            TraderLocation("north_west", TraderDimension.OVERWORLD, -25008.5, 71.0, -23993.5, -120f),
            TraderLocation("south", TraderDimension.OVERWORLD, 18.5, 116.0, 25003.5, 145f),
            TraderLocation("south_east", TraderDimension.OVERWORLD, 24998.5, 114.0, 25011.5, -135f),
            TraderLocation("south_west", TraderDimension.OVERWORLD, -24995.5, 100.0, 25013.5, -135f),
            TraderLocation("east", TraderDimension.OVERWORLD, 25005.5, 98.0, -4.5, 45f),
            TraderLocation("west", TraderDimension.OVERWORLD, -25005.5, 76.0, 0.5, -90f),
        )
    }
}
