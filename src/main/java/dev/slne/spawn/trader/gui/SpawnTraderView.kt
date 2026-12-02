package dev.slne.spawn.trader.gui

import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.spawn.trader.plugin
import dev.slne.spawn.trader.service.traderTradeService
import dev.slne.spawn.trader.trades.Trades
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.ViewConfigBuilder
import me.devnatan.inventoryframework.context.OpenContext
import me.devnatan.inventoryframework.context.RenderContext
import net.kyori.adventure.text.format.NamedTextColor
import org.bukkit.inventory.ItemStack

object SpawnTraderView : View() {
    override fun onInit(config: ViewConfigBuilder) {
        config
            .size(6)
            .layout(
                "OOOOOOOOO",
                "O       O",
                "O  A B  O",
                "O  C L  O",
                "O       O",
                "OOOO-OOOO"
            )
            .cancelInteractions()
    }

    override fun onOpen(open: OpenContext) {
        val language = SurfCoreApi.language(open.player)
        open.modifyConfig().title(SurfTranslationsApi.translate(language, "spawn-trader.menu.title"))
    }

    override fun onFirstRender(render: RenderContext) {
        val language = SurfCoreApi.language(render.player)

        render.layoutSlot('O', outlineItem)
        render.layoutSlot('-', closeItem(language)).onClick { click ->
            click.playGeneralClickSound()
            click.closeForPlayer()
        }
        render.layoutSlot('A', tradeIcon(Trades.INVISIBLE_ITEM_FRAME, language)).onClick { onClick ->
            onClick.playGeneralClickSound()
            plugin.launch {
                traderTradeService.buy(Trades.INVISIBLE_ITEM_FRAME, onClick.player)
            }
        }
        render.layoutSlot('B', tradeIcon(Trades.LIGHT_BLOCK, language)).onClick { onClick ->
            onClick.playGeneralClickSound()
            plugin.launch {
                traderTradeService.buy(Trades.LIGHT_BLOCK, onClick.player)
            }
        }
        render.layoutSlot('C', tradeIcon(Trades.GLOBE_BANNER_PATTERN, language)).onClick { onClick ->
            onClick.playGeneralClickSound()
            plugin.launch {
                traderTradeService.buy(Trades.GLOBE_BANNER_PATTERN, onClick.player)
            }
        }
        render.layoutSlot('L', tradeIcon(Trades.TRADER_CLOCK, language)).onClick { click ->
            click.playGeneralClickSound()
            plugin.launch {
                traderTradeService.buy(Trades.TRADER_CLOCK, click.player)
            }
        }
    }

    private fun tradeIcon(trade: Trades, language: String): ItemStack = trade.item(language).apply {
        displayName(trade.displayName(language))

        buildLore {
            +SurfTranslationsApi.translate(language, trade.descriptionKey)
            emptyLine()
            +SurfTranslationsApi.translate(language, "spawn-trader.menu.price", "price" to trade.price)
                .colorIfAbsent(NamedTextColor.WHITE)
            emptyLine()
            +SurfTranslationsApi.translate(language, "spawn-trader.menu.buy-hint")
        }
    }
}
