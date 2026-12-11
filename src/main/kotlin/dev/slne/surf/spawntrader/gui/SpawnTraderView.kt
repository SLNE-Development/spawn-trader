package dev.slne.surf.spawntrader.gui

import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.dsl.slot
import dev.slne.surf.api.paper.inventory.framework.view.AbstractSurfView
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.containerDefaults
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.surfView
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.spawntrader.trades.Trades
import org.bukkit.inventory.ItemStack

/** Row of the trade icons (one-based). */
private const val TRADE_ROW = 2

/** One-based columns of the trade icons, in the order of [Trades.entries]. */
private val TRADE_COLUMNS = intArrayOf(2, 4, 6, 8)

/** The trader's shop: one item per trade, a click opens [tradeBuyView] for it. */
val spawnTraderView: AbstractSurfView = surfView("Fahrender Händler") {
    settings {
        rows(3)
        navigateBackOnOutsideClick(false)
    }

    containerDefaults {
        blockRow(1)
        // blockRow counts columns from zero, slot() from one.
        blockRow(TRADE_ROW, exemptColumns = TRADE_COLUMNS.map { it - 1 }.toIntArray())
        blockRow(3)
    }

    onOpen {
        modifyConfig().title(SurfTranslationsApi.translate(SurfCoreApi.language(player), "spawn-trader.menu.title"))
    }

    onFirstRender {
        val language = SurfCoreApi.language(player)

        Trades.entries.zip(TRADE_COLUMNS.toList()).forEach { (trade, column) ->
            slot(TRADE_ROW, column) {
                withItem(listItem(trade, language))
                onItemClick {
                    playClickSound()
                    openForPlayer(tradeBuyView, mapOf(TRADE_DATA_KEY to trade))
                }
            }
        }
    }
}

/** A trade as the shop lists its shops: sale information, then what a click does. */
private fun listItem(trade: Trades, language: String): ItemStack = tradeItem(trade, language) {
    saleInformation(trade, language)
    emptyLine()
    +traderText(language, "spawn-trader.menu.buy-hint")
}
