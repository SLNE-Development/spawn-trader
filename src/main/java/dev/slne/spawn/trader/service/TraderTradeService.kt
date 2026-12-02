package dev.slne.spawn.trader.service

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import dev.slne.spawn.trader.plugin
import dev.slne.spawn.trader.trades.Trades
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.player.SurfPlayer
import dev.slne.surf.core.api.transaction.SurfTransactionApi
import dev.slne.surf.core.api.transaction.TransactionResult
import kotlinx.coroutines.withContext
import org.bukkit.entity.Player
import java.util.*
import java.util.concurrent.ConcurrentHashMap

val traderTradeService = TraderTradeService()

class TraderTradeService {
    private val inProcess = ConcurrentHashMap.newKeySet<UUID>()

    suspend fun buy(trade: Trades, player: Player) {
        val uuid = player.uniqueId
        val started = inProcess.add(uuid)

        if (!started) {
            SurfCoreApi.sendTranslated(player, "spawn-trader.buy.in-progress")
            return
        }

        try {
            val price = trade.price

            val result =
                SurfPlayer(uuid).withdraw(price.toBigDecimal(), SurfTransactionApi.defaultCurrency)

            when (result) {
                is TransactionResult.DatabaseError ->
                    SurfCoreApi.sendTranslated(player, "spawn-trader.buy.database-error")

                TransactionResult.SenderInsufficientFunds ->
                    SurfCoreApi.sendTranslated(player, "spawn-trader.buy.trader-insufficient-funds")

                TransactionResult.ReceiverInsufficientFunds ->
                    SurfCoreApi.sendTranslated(player, "spawn-trader.buy.insufficient-funds")

                is TransactionResult.CurrencyDisabled, is TransactionResult.TransfersLocked ->
                    SurfCoreApi.sendTranslated(player, "spawn-trader.buy.unavailable")

                is TransactionResult.Success, is TransactionResult.TransferSuccess -> {
                    val language = SurfCoreApi.language(player)

                    withContext(plugin.entityDispatcher(player)) {
                        player.inventory.addItem(trade.item(language)).forEach { (_, stack) ->
                            player.world.dropItem(player.location, stack).owner = uuid
                        }
                    }

                    SurfCoreApi.sendTranslated(
                        player, "spawn-trader.buy.success",
                        "item" to trade.displayName(language),
                        "price" to price,
                    )
                }
            }
        } finally {
            inProcess.remove(uuid)
        }
    }
}
