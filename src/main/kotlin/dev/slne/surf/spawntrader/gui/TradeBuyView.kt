package dev.slne.surf.spawntrader.gui

import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.view.AbstractSurfView
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.containerDefaults
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.onInit
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.api.paper.inventory.framework.view.state.mutableState
import dev.slne.surf.api.paper.inventory.framework.view.state.set
import dev.slne.surf.api.paper.inventory.framework.view.surfView
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.spawntrader.plugin
import dev.slne.surf.spawntrader.service.traderTradeService
import dev.slne.surf.spawntrader.service.traderVisibilityService
import dev.slne.surf.spawntrader.trades.Trades
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.inventory.ItemStack

/** Key of the [Trades] entry in the initial data the buy view is opened with. */
const val TRADE_DATA_KEY = "trade"

/** The most items of one trade a player can buy at once. */
const val MAX_BUY_AMOUNT = 64

/**
 * Buying one trade, laid out like the shop's buy view: the item sets the amount (left/right click
 * ±1, with shift the maximum/minimum), the check mark buys, the cancel button goes back to the
 * trader's menu.
 */
val tradeBuyView: AbstractSurfView = surfView("Items kaufen") {
    val tradeState = initialState<Trades>(TRADE_DATA_KEY)
    val amountState = mutableState(1)

    settings {
        rows(3)
        cancelAllInteractions()
        navigateBackOnOutsideClick(false)
    }

    containerDefaults {
        blockRow(1)
        blockRow(2)
        blockRow(3)
    }

    onInit {
        layout(
            "         ",
            "    I C  ",
            "B        ",
        )
    }

    onOpen {
        modifyConfig().title(
            SurfTranslationsApi.translate(SurfCoreApi.language(player), "spawn-trader.buy-menu.title")
        )
    }

    onFirstRender {
        val language = SurfCoreApi.language(player)
        val trade = tradeState[this]

        layoutSlot('I')
            .renderWith { amountItem(trade, amountState[this@onFirstRender], language) }
            .onClick { click ->
                val current = amountState[click]
                val newAmount = when {
                    click.isShiftLeftClick -> MAX_BUY_AMOUNT
                    click.isShiftRightClick -> 1
                    click.isLeftClick -> current + 1
                    click.isRightClick -> current - 1
                    else -> return@onClick
                }.coerceIn(1, MAX_BUY_AMOUNT)

                if (newAmount == current) {
                    click.playNoSound()
                    return@onClick
                }

                click.playClickSound()
                amountState[click] = newAmount
                click.update()
            }

        layoutSlot('C')
            .renderWith { confirmIcon(trade, amountState[this@onFirstRender], language) }
            .onClick { click ->
                val amount = amountState[click]
                click.playClickSound()
                click.closeForPlayer()

                if (!traderVisibilityService.visible) {
                    SurfCoreApi.sendTranslated(click.player, "spawn-trader.buy.trader-left")
                    return@onClick
                }

                plugin.launch { traderTradeService.buy(trade, click.player, amount) }
            }

        layoutSlot('B', cancelIcon(language)).onClick { click ->
            click.playClickSound()
            click.openForPlayer(spawnTraderView)
        }
    }
}

/** The trade with its sale information, the purchase so far and the controls of the amount. */
private fun amountItem(trade: Trades, amount: Int, language: String): ItemStack =
    tradeItem(trade, language) {
        saleInformation(trade, language)
        emptyLine()
        purchaseInformation(trade, amount, language, withHeading = true)
        emptyLine()
        +traderText(language, "spawn-trader.buy-menu.controls-heading")
        +traderText(language, "spawn-trader.buy-menu.control-add", *KEY_SYMBOLS)
        +traderText(language, "spawn-trader.buy-menu.control-max", *KEY_SYMBOLS, "max" to MAX_BUY_AMOUNT)
        +traderText(language, "spawn-trader.buy-menu.control-remove", *KEY_SYMBOLS)
        +traderText(language, "spawn-trader.buy-menu.control-min", *KEY_SYMBOLS)
    }

/** The mouse buttons as the client shows them, and shift, in white like the shop's controls. */
private val KEY_SYMBOLS: Array<Pair<String, Any>> = arrayOf(
    "left" to Component.keybind("key.mouse.left", NamedTextColor.WHITE),
    "right" to Component.keybind("key.mouse.right", NamedTextColor.WHITE),
    "shift" to Component.text("Shift", NamedTextColor.WHITE),
)

private fun confirmIcon(trade: Trades, amount: Int, language: String): ItemStack =
    viewIcon(ViewIconType.CHECK, ViewIconColor.GREEN) {
        displayName(SurfTranslationsApi.translate(language, "spawn-trader.buy-menu.confirm"))

        buildLore {
            emptyLine()
            +traderText(language, "spawn-trader.buy-menu.confirm-hint")
            emptyLine()
            purchaseInformation(trade, amount, language, withHeading = false)
        }
    }

private fun cancelIcon(language: String): ItemStack =
    viewIcon(ViewIconType.RELOAD, ViewIconColor.RED) {
        displayName(SurfTranslationsApi.translate(language, "spawn-trader.buy-menu.cancel"))
    }

/** Amount and total price of the purchase, optionally under its heading. */
private fun LoreBuilder.purchaseInformation(trade: Trades, amount: Int, language: String, withHeading: Boolean) {
    if (withHeading) +traderText(language, "spawn-trader.buy-menu.purchase-heading")
    +traderText(language, "spawn-trader.buy-menu.amount", "amount" to amount)
    +traderText(language, "spawn-trader.buy-menu.total", "price" to trade.price.toLong() * amount)
}
