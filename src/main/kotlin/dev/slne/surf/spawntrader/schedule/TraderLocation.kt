package dev.slne.surf.spawntrader.schedule

import org.bukkit.Location

/**
 * The places a trader NPC stands while the trader is around, one NPC per entry.
 *
 * Each entry names its [dimension]; to put a trader into the nether or the end, add an entry with
 * [TraderDimension.NETHER] or [TraderDimension.END].
 */
enum class TraderLocation(
    val dimension: TraderDimension,
    private val x: Double,
    private val y: Double,
    private val z: Double,
    private val yaw: Float,
    private val pitch: Float = 0f,
) {
    CENTRAL(TraderDimension.OVERWORLD, 14.5, 73.0, 15.5, 140f),
    NORTH(TraderDimension.OVERWORLD, -14.5, 75.0, -24993.5, -130f),
    NORTH_EAST(TraderDimension.OVERWORLD, 25008.5, 81.0, -25001.5, 90f),
    NORTH_WEST(TraderDimension.OVERWORLD, -25008.5, 71.0, -23993.5, -120f),
    SOUTH(TraderDimension.OVERWORLD, 18.5, 116.0, 25003.5, 145f),
    SOUTH_EAST(TraderDimension.OVERWORLD, 24998.5, 114.0, 25011.5, -135f),
    SOUTH_WEST(TraderDimension.OVERWORLD, -24995.5, 100.0, 25013.5, -135f),
    EAST(TraderDimension.OVERWORLD, 25005.5, 98.0, -4.5, 45f),
    WEST(TraderDimension.OVERWORLD, -25005.5, 76.0, 0.5, -90f);

    /** The unique name of the NPC standing here. */
    val npcName: String get() = "$NPC_NAME_PREFIX${name.lowercase()}"

    /** This location in its dimension's world, or `null` if that world is not loaded. */
    fun toLocation(): Location? = dimension.world()?.let { Location(it, x, y, z, yaw, pitch) }

    companion object {
        /** Prefix of the unique names of all trader NPCs. */
        const val NPC_NAME_PREFIX = "spawn_trader_"
    }
}
