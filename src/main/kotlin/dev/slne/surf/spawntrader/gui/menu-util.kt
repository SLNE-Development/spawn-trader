package dev.slne.surf.spawntrader.gui

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.spawntrader.trades.Trades
import dev.slne.surf.spawntrader.util.TRADER_COLOR
import me.devnatan.inventoryframework.RootView
import me.devnatan.inventoryframework.context.Context
import net.kyori.adventure.text.Component
import org.bukkit.Sound
import org.bukkit.inventory.ItemStack

/** Whether this view is one of the trader's menus, which close when the trader leaves. */
fun RootView.isTraderMenu(): Boolean = this === spawnTraderView || this === tradeBuyView

internal fun Context.playClickSound() {
    player.playSound(true) {
        type(Sound.UI_BUTTON_CLICK)
    }
}

internal fun Context.playNoSound() {
    player.playSound(true) {
        type(Sound.ENTITY_VILLAGER_NO)
    }
}

/** A menu text whose untagged parts are in the trader's green, like the shop's yellow labels. */
internal fun traderText(language: String, key: String, vararg arguments: Pair<String, Any>): Component =
    SurfTranslationsApi.translate(language, key, *arguments).colorIfAbsent(TRADER_COLOR)

/**
 * The trade's item named after the trade, its lore built by [block] below the trade's description,
 * the same way the shop lists the item's own lore first.
 */
internal fun tradeItem(trade: Trades, language: String, block: LoreBuilder.() -> Unit): ItemStack =
    trade.item(language).apply {
        displayName(trade.displayName(language))

        buildLore {
            +SurfTranslationsApi.translate(language, trade.descriptionKey)
            emptyLine()
            block()
        }
    }

/** The "sale information" section: heading and price per item. */
internal fun LoreBuilder.saleInformation(trade: Trades, language: String) {
    +traderText(language, "spawn-trader.menu.sale-heading")
    +traderText(language, "spawn-trader.menu.price", "price" to trade.price)
}
