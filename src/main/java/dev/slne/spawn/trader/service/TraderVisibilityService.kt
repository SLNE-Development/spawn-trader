package dev.slne.spawn.trader.service

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.globalRegionDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.spawn.trader.gui.SpawnTraderView
import dev.slne.spawn.trader.plugin
import dev.slne.spawn.trader.task.TimeTask
import dev.slne.surf.api.core.util.mutableObject2ObjectMapOf
import dev.slne.surf.api.core.util.toObjectSet
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.npc.api.dsl.npc
import dev.slne.surf.npc.api.npc.Npc
import dev.slne.surf.npc.api.npc.skin.NpcSkin
import dev.slne.surf.npc.api.npc.skin.NpcSkinPart
import kotlinx.coroutines.withContext
import me.devnatan.inventoryframework.context.RenderContext
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.entity.EntityType
import kotlin.random.Random

val traderVisibilityService = TraderVisibilityService()

/** Number of variants of each broadcast: `spawn-trader.broadcast.appear-1` … `-4`, `leave-1` … `-4`. */
private const val BROADCAST_VARIANTS = 4

/** The NPC name is one for all viewers, so it is shown in German, the network's default. */
private const val NPC_NAME_LANGUAGE = "de"

/** Sends a random variant of the broadcast [kind] to every player in their language and to the console. */
private fun broadcastRandom(kind: String) {
    val key = "spawn-trader.broadcast.$kind-${Random.nextInt(1, BROADCAST_VARIANTS + 1)}"

    Bukkit.getOnlinePlayers().forEach { SurfCoreApi.sendTranslated(it, key) }
    SurfCoreApi.sendTranslated(Bukkit.getConsoleSender(), key)
}

class TraderVisibilityService {
    var visible = false

    val npcs = mutableObject2ObjectMapOf<String, Npc>()

    fun onNewDay(day: Int) {
        if (isVisible(day)) {
            if (!visible) {
                showNpc()
                visible = true
            }
        } else {
            if (visible) {
                plugin.launch {
                    hideNpc()
                }

                visible = false
            }
        }
    }

    fun create() {
        if (isVisible(getCurrentDay())) {
            showNpc()
            visible = true
        } else {
            plugin.launch {
                hideNpc()
            }

            visible = false
        }
    }

    private fun getCurrentDay() = (TimeTask.world.fullTime / 24000).toInt()

    private fun isVisible(day: Int): Boolean = day % 10 == 0 && TimeTask.world.isClearWeather

    private fun showNpc() {
        SpawnTraderLocations.entries.forEach {
            val npc = npc {
                displayName {
                    append(SurfTranslationsApi.translate(NPC_NAME_LANGUAGE, "spawn-trader.npc.name"))
                }
                uniqueName = "spawn_trader_${it.name.lowercase()}"
                location = it.location
                type = EntityType.MANNEQUIN
                skin = NpcSkin(
                    "Trader",
                    "ewogICJ0aW1lc3RhbXAiIDogMTcyOTY0ODAyNzY3NCwKICAicHJvZmlsZUlkIiA6ICIxZGI3ZjUxYWZmOWM0NTcyOGZmNmU5MjMxMmZhZGZkOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJsdXNtZW4iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTBlYjEzZTU4Y2Q5ZmZhYWUxYzExZGVhOTBjYjgxMDAwZTVjZTViZDFiMDk1OWIxNTRmZTUxNzUwM2E4ZjlkIgogICAgfQogIH0KfQ==",
                    "OncYZhOLAQlU7jN5hTMw8U7MQsPS0rpUqlMGD6owDnsxcd4A099LBU1TtHJQTv/YsX+YO/cwduXud7xbZeky2seIiI9S203xCFS/SdvpS7DJH0Znpz3dqGUXndVkC19PRIyaaPDhL6LsTVt7P2ACnbI0LFZkZxd/YK0zqJPFN4XHM7G9bk3R+EXPRoAfQ5otXvW5RwSjetI4bvYL0aJrU5BrWkuIvbdxyUxLtaxEKivqBVjB82/mnf9YiDyX09pVmcmoYGNiu+ggThV2wb4Ru2JBzirA5q0f9v+QTrScIqa0dL28Va9QToQ/OwE16PGJEIPeN0ZBgYjbIjvKED1EzCgoi6xgsWqrAu/8aUesyroTlal8xfsUqAL7lx9crQKbd3A+R8wXrHgaTbYY+qbZIF47lP0/BVyCdNwn1FncoY2iK9pgchp3Qp/2puVgFjw0eVEChET83yFEowAa+aHpNu4ZLs4maJQXwkp4Ai+PBTJxBWHYN0OdgVDBNAGByt7z/zuF8Al8OqANj1oBR7y1Xdsy0K8T63aO02BfrvFWqjoLOXAaRDtS164J5b6siESQ9ZnI26/UEYMy+DpeI9sf2jmwnNliO2FpKVjH+TQHHVmLlvGVeIcNdV+nEu7PAQZyaL9kL2V4OSzj302zpktrPs5Nxe+KxY+qtJLDiVFFM8I=",
                    NpcSkinPart.entries.toObjectSet()
                )
            }

            npcs[it.name] = npc
        }

        broadcastRandom("appear")
    }

    private suspend fun hideNpc() {
        withContext(plugin.globalRegionDispatcher) {
            npcs.forEach {
                it.value.delete()
            }
        }

        Bukkit.getOnlinePlayers().forEach {
            withContext(plugin.entityDispatcher(it)) {
                val openChestInv =
                    it.openInventory.topInventory.holder as? RenderContext ?: return@withContext

                if (openChestInv.root is SpawnTraderView) {
                    it.closeInventory()
                }
            }
        }

        broadcastRandom("leave")
    }

    enum class SpawnTraderLocations(
        x: Double,
        y: Double,
        z: Double,
        yaw: Float,
        pitch: Float
    ) {
        CENTRAL(14.5, 73.0, 15.5, 140f, 0f),
        NORTH(-14.5, 75.0, -24993.5, -130f, 0f),
        NORTH_EAST(25008.5, 81.0, -25001.5, 90f, 0f),
        NORTH_WEST(-25008.5, 71.0, -23993.5, -120f, 0f),
        SOUTH(18.5, 116.0, 25003.5, 145f, 0f),
        SOUTH_EAST(24998.5, 114.0, 25011.5, -135f, 0f),
        SOUTH_WEST(-24995.5, 100.0, 25013.5, -135f, 0f),
        EAST(25005.5, 98.0, -4.5, 45f, 0f),
        WEST(-25005.5, 76.0, 0.5, -90f, 0f);

        val location = Location(TimeTask.world, x, y, z, yaw, pitch)
    }
}