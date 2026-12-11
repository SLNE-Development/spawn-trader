package dev.slne.surf.spawntrader.service

import com.github.shynixn.mccoroutine.folia.globalRegionDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.spawntrader.config.SpawnTraderConfig
import dev.slne.surf.spawntrader.gui.isTraderMenu
import dev.slne.surf.spawntrader.plugin
import dev.slne.surf.spawntrader.schedule.TraderSchedule
import dev.slne.surf.api.core.util.toObjectSet
import dev.slne.surf.api.paper.util.forEachPlayerInRegion
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.npc.api.SurfNpcApi
import dev.slne.surf.npc.api.dsl.npc
import dev.slne.surf.npc.api.npc.Npc
import dev.slne.surf.npc.api.npc.skin.NpcSkin
import dev.slne.surf.npc.api.npc.skin.NpcSkinPart
import kotlinx.coroutines.withContext
import me.devnatan.inventoryframework.context.RenderContext
import org.bukkit.Bukkit
import org.bukkit.entity.EntityType
import java.util.concurrent.ConcurrentHashMap
import kotlin.random.Random

val traderVisibilityService = TraderVisibilityService()

/** Number of variants of each broadcast: `spawn-trader.broadcast.appear-1` … `-4`, `leave-1` … `-4`. */
private const val BROADCAST_VARIANTS = 4

/** The NPC name is one for all viewers, so it is shown in German, the network's default. */
private const val NPC_NAME_LANGUAGE = "de"

private val TRADER_SKIN = NpcSkin(
    "Trader",
    "ewogICJ0aW1lc3RhbXAiIDogMTcyOTY0ODAyNzY3NCwKICAicHJvZmlsZUlkIiA6ICIxZGI3ZjUxYWZmOWM0NTcyOGZmNmU5MjMxMmZhZGZkOSIsCiAgInByb2ZpbGVOYW1lIiA6ICJsdXNtZW4iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTBlYjEzZTU4Y2Q5ZmZhYWUxYzExZGVhOTBjYjgxMDAwZTVjZTViZDFiMDk1OWIxNTRmZTUxNzUwM2E4ZjlkIgogICAgfQogIH0KfQ==",
    "OncYZhOLAQlU7jN5hTMw8U7MQsPS0rpUqlMGD6owDnsxcd4A099LBU1TtHJQTv/YsX+YO/cwduXud7xbZeky2seIiI9S203xCFS/SdvpS7DJH0Znpz3dqGUXndVkC19PRIyaaPDhL6LsTVt7P2ACnbI0LFZkZxd/YK0zqJPFN4XHM7G9bk3R+EXPRoAfQ5otXvW5RwSjetI4bvYL0aJrU5BrWkuIvbdxyUxLtaxEKivqBVjB82/mnf9YiDyX09pVmcmoYGNiu+ggThV2wb4Ru2JBzirA5q0f9v+QTrScIqa0dL28Va9QToQ/OwE16PGJEIPeN0ZBgYjbIjvKED1EzCgoi6xgsWqrAu/8aUesyroTlal8xfsUqAL7lx9crQKbd3A+R8wXrHgaTbYY+qbZIF47lP0/BVyCdNwn1FncoY2iK9pgchp3Qp/2puVgFjw0eVEChET83yFEowAa+aHpNu4ZLs4maJQXwkp4Ai+PBTJxBWHYN0OdgVDBNAGByt7z/zuF8Al8OqANj1oBR7y1Xdsy0K8T63aO02BfrvFWqjoLOXAaRDtS164J5b6siESQ9ZnI26/UEYMy+DpeI9sf2jmwnNliO2FpKVjH+TQHHVmLlvGVeIcNdV+nEu7PAQZyaL9kL2V4OSzj302zpktrPs5Nxe+KxY+qtJLDiVFFM8I=",
    NpcSkinPart.entries.toObjectSet()
)

/** Sends a random variant of the broadcast [kind] to every player in their language and to the console. */
private fun broadcastRandom(kind: String) {
    val key = "spawn-trader.broadcast.$kind-${Random.nextInt(1, BROADCAST_VARIANTS + 1)}"

    Bukkit.getOnlinePlayers().forEach { SurfCoreApi.sendTranslated(it, key) }
    SurfCoreApi.sendTranslated(Bukkit.getConsoleSender(), key)
}

/** Spawns the trader NPCs on the trader's days and removes them again afterwards. */
class TraderVisibilityService {
    /** Whether the trader is around right now. */
    @Volatile
    var visible = false
        private set

    /** The spawned NPCs by their unique name. */
    private val npcs = ConcurrentHashMap<String, Npc>()

    /** Lets the trader appear or leave depending on whether [day] is one of his days. */
    fun onNewDay(day: Int) {
        val shouldBeVisible = TraderSchedule.isTraderDay(day) && TraderSchedule.world.isClearWeather
        if (shouldBeVisible == visible) return

        visible = shouldBeVisible

        if (shouldBeVisible) {
            spawnNpcs()
            broadcastRandom("appear")
        } else {
            plugin.launch { leave() }
        }
    }

    /** Removes all trader NPCs without announcing it, e.g. when the plugin is disabled. */
    fun despawnAll() {
        visible = false
        deleteNpcs()
    }

    /** Moves the NPCs to the locations of the current config, if the trader is around. */
    fun respawn() {
        if (!visible) return

        plugin.launch(plugin.globalRegionDispatcher) {
            deleteNpcs()
            spawnNpcs()
        }
    }

    private fun spawnNpcs() {
        SpawnTraderConfig.getConfig().locations.forEach { traderLocation ->
            val npcName = traderLocation.npcName
            if (npcs.containsKey(npcName)) {
                plugin.logger.warning("Trader ${traderLocation.name} not spawned: another location has the same name")
                return@forEach
            }

            // A leftover NPC of the same name, e.g. from a reload, would otherwise stay where it is.
            SurfNpcApi.getNpc(npcName)?.delete()

            val location = traderLocation.toLocation()
            if (location == null) {
                plugin.logger.warning(
                    "Trader ${traderLocation.name} not spawned: no world of dimension ${traderLocation.dimension} is loaded"
                )
                return@forEach
            }

            npcs[npcName] = npc {
                displayName {
                    append(SurfTranslationsApi.translate(NPC_NAME_LANGUAGE, "spawn-trader.npc.name"))
                }
                uniqueName = npcName
                this.location = location
                type = EntityType.MANNEQUIN
                skin = TRADER_SKIN
            }
        }
    }

    private fun deleteNpcs() {
        npcs.values.forEach { it.delete() }
        npcs.clear()
    }

    private suspend fun leave() {
        withContext(plugin.globalRegionDispatcher) {
            deleteNpcs()
        }

        forEachPlayerInRegion(plugin, { player ->
            val context = player.openInventory.topInventory.holder as? RenderContext

            if (context != null && context.root.isTraderMenu()) {
                player.closeInventory()
            }
        })

        broadcastRandom("leave")
    }
}
