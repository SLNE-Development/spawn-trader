package dev.slne.surf.spawntrader.util

import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

private val TRADER_CLOCK_KEY = NamespacedKey("spawn-trader", "trader_clock")

/**
 * The clock as it was sold before its texts became translatable. Clocks bought back then carry
 * no marker, so they are recognised by comparing them with this item. Its German texts are kept
 * on purpose: they have to match those old items exactly.
 */
private val legacyTraderClock by lazy {
    buildItem(Material.CLOCK) {
        editMeta { it.setEnchantmentGlintOverride(true) }
        displayName { variableValue("Händlers Uhr") }
        buildLore { line { spacer("Eine uralte Uhr...") } }
    }
}

/** The trader's clock with its name and lore in [language], marked so it is found in any language. */
fun traderClock(language: String): ItemStack = buildItem(Material.CLOCK) {
    editMeta {
        it.setEnchantmentGlintOverride(true)
        it.persistentDataContainer.set(TRADER_CLOCK_KEY, PersistentDataType.BOOLEAN, true)
    }
    displayName(SurfTranslationsApi.translate(language, "spawn-trader.item.trader-clock-name"))
    buildLore { +SurfTranslationsApi.translate(language, "spawn-trader.item.trader-clock-lore") }
}

/** Whether this item is a trader's clock, bought in any language or before the translation. */
fun ItemStack.isTraderClock(): Boolean {
    if (type != Material.CLOCK) return false
    return persistentDataContainer.has(TRADER_CLOCK_KEY, PersistentDataType.BOOLEAN) ||
            isSimilar(legacyTraderClock)
}
