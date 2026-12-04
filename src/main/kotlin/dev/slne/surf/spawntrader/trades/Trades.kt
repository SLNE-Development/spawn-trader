package dev.slne.surf.spawntrader.trades

import dev.slne.surf.spawntrader.util.TRADER_COLOR
import dev.slne.surf.spawntrader.util.traderClock
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import net.kyori.adventure.text.Component
import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.ItemType

/**
 * @param key the trade's part of its translation keys (`spawn-trader.trade.<key>`,
 *   `spawn-trader.menu.<key>-description`)
 * @param createItem the item a buyer receives, with its texts in the given language
 */
@Suppress("UnstableApiUsage")
enum class Trades(
    private val key: String,
    val price: Int,
    private val createItem: (language: String) -> ItemStack,
) {
    INVISIBLE_ITEM_FRAME("invisible-item-frame", 100, { language ->
        Bukkit.getItemFactory()
            .createItemStack("item_frame[entity_data={id:\"minecraft:item_frame\",Invisible:1b}]")
            .apply {
                buildLore {
                    +SurfTranslationsApi.translate(language, "spawn-trader.item.invisible-item-frame-lore")
                }
            }
    }),
    LIGHT_BLOCK("light-block", 50, { ItemType.LIGHT.createItemStack() }),
    GLOBE_BANNER_PATTERN("globe-banner-pattern", 1000, { ItemType.GLOBE_BANNER_PATTERN.createItemStack() }),
    TRADER_CLOCK("trader-clock", 10000, { language -> traderClock(language) });

    /** Translation key of the description line in the trader's menu. */
    val descriptionKey: String get() = "spawn-trader.menu.$key-description"

    /** The trade's name in [language], in the trader's green. */
    fun displayName(language: String): Component =
        SurfTranslationsApi.translate(language, "spawn-trader.trade.$key").colorIfAbsent(TRADER_COLOR)

    /** One item of this trade with its texts in [language]. */
    fun item(language: String): ItemStack = createItem(language)
}
