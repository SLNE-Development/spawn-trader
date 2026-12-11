package dev.slne.surf.spawntrader.schedule

import dev.slne.surf.spawntrader.service.traderVisibilityService
import dev.slne.surf.core.api.SurfCoreApi
import org.bukkit.World
import org.bukkit.command.CommandSender

/**
 * When the trader is around: every [VISIBLE_EVERY_DAYS]-th Minecraft day of the overworld, as long
 * as the weather is clear at the start of that day.
 */
object TraderSchedule {
    /** Ticks in one Minecraft day. */
    const val TICKS_PER_DAY = 24_000L

    /** The trader appears on every day whose number is a multiple of this. */
    const val VISIBLE_EVERY_DAYS = 10

    private const val TICKS_PER_SECOND = 20L

    /** The world whose time drives the schedule: always the overworld, never the nether or the end. */
    val world: World get() = TraderDimension.OVERWORLD.worldOrThrow()

    /** The number of the current Minecraft day of the overworld. */
    fun currentDay(): Int = (world.fullTime / TICKS_PER_DAY).toInt()

    /** Whether [day] is one of the trader's days; the weather is not checked. */
    fun isTraderDay(day: Int): Boolean = day % VISIBLE_EVERY_DAYS == 0

    /** The first trader day after [day]. */
    fun nextTraderDay(day: Int): Int = (day / VISIBLE_EVERY_DAYS + 1) * VISIBLE_EVERY_DAYS

    /** The first tick of [day]. */
    fun startTickOf(day: Int): Long = day * TICKS_PER_DAY

    /**
     * Sends the time until the trader leaves ([visibleKey]: `{hours}`, `{minutes}`) or appears
     * ([hiddenKey]: `{days}`, `{hours}`, `{minutes}`) to [receiver], in real time.
     */
    fun sendStatus(receiver: CommandSender, visibleKey: String, hiddenKey: String) {
        val fullTime = world.fullTime
        val currentDay = (fullTime / TICKS_PER_DAY).toInt()

        if (traderVisibilityService.visible) {
            val remaining = RealTime.ofTicks(startTickOf(currentDay + 1) - fullTime)

            SurfCoreApi.sendTranslated(
                receiver, visibleKey,
                "hours" to remaining.hours,
                "minutes" to remaining.minutes,
            )
        } else {
            val nextDay = nextTraderDay(currentDay)
            val remaining = RealTime.ofTicks(startTickOf(nextDay) - fullTime)

            SurfCoreApi.sendTranslated(
                receiver, hiddenKey,
                "days" to nextDay - currentDay,
                "hours" to remaining.hours,
                "minutes" to remaining.minutes,
            )
        }
    }

    /** A real-time duration split into whole [hours] and the [minutes] left over. */
    private data class RealTime(val hours: Long, val minutes: Long) {
        companion object {
            fun ofTicks(ticks: Long): RealTime {
                val totalMinutes = ticks / TICKS_PER_SECOND / 60
                return RealTime(totalMinutes / 60, totalMinutes % 60)
            }
        }
    }
}
