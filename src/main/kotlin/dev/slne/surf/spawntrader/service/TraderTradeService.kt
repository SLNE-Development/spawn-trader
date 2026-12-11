package dev.slne.surf.spawntrader.service

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.player.SurfPlayer
import dev.slne.surf.core.api.transaction.SurfTransactionApi
import dev.slne.surf.core.api.transaction.TransactionResult
import dev.slne.surf.spawntrader.plugin
import dev.slne.surf.spawntrader.trades.Trades
import kotlinx.coroutines.withContext
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*
import java.util.concurrent.ConcurrentHashMap

val traderTradeService = TraderTradeService()

/** Sells the trader's items: takes the money, then hands out the items. */
class TraderTradeService {
    private val inProcess = ConcurrentHashMap.newKeySet<UUID>()

    /**
     * Sells [amount] items of [trade] to [player]. Items that do not fit into the inventory are
     * dropped at the player's feet, owned by them.
     */
    suspend fun buy(trade: Trades, player: Player, amount: Int) {
        require(amount > 0) { "amount must be positive, was $amount" }

        val uuid = player.uniqueId
        if (!inProcess.add(uuid)) {
            SurfCoreApi.sendTranslated(player, "spawn-trader.buy.in-progress")
            return
        }

        try {
            val totalPrice = trade.price.toLong() * amount
            val result = SurfPlayer(uuid).withdraw(totalPrice.toBigDecimal(), SurfTransactionApi.defaultCurrency)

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
                        val stacks = stacksOf(trade.item(language), amount)
                        player.inventory.addItem(*stacks).values.forEach { leftover ->
                            player.world.dropItem(player.location, leftover).owner = uuid
                        }
                    }

                    SurfCoreApi.sendTranslated(
                        player, "spawn-trader.buy.success",
                        "amount" to amount,
                        "item" to trade.displayName(language),
                        "price" to totalPrice,
                    )
                }
            }
        } finally {
            inProcess.remove(uuid)
        }
    }

    /** [amount] items like [item], split into stacks no larger than the item's max stack size. */
    private fun stacksOf(item: ItemStack, amount: Int): Array<ItemStack> {
        val stackSize = item.maxStackSize
        return (0 until amount step stackSize)
            .map { item.asQuantity(minOf(stackSize, amount - it)) }
            .toTypedArray()
    }
}
