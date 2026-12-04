package dev.slne.surf.spawntrader.schedule

import org.bukkit.Bukkit
import org.bukkit.World

/**
 * The dimension a trader location lies in. The world is looked up by its environment, so it does not
 * matter in which order the server loaded its worlds.
 */
enum class TraderDimension(private val environment: World.Environment) {
    OVERWORLD(World.Environment.NORMAL),
    NETHER(World.Environment.NETHER),
    END(World.Environment.THE_END);

    /** The loaded world of this dimension, or `null` if the server has none (e.g. the end is disabled). */
    fun world(): World? = Bukkit.getWorlds().firstOrNull { it.environment == environment }

    /** The loaded world of this dimension. */
    fun worldOrThrow(): World = checkNotNull(world()) { "No world of dimension $this is loaded" }
}
