package dev.slne.spawn.trader.gui

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.context.Context
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.inventory.ItemStack

val View.outlineItem: ItemStack
    get() = buildItem(Material.GRAY_STAINED_GLASS_PANE) {
        displayName {
            spacer("")
        }
    }

fun Context.playGeneralClickSound() {
    player.playSound(true) {
        type(Sound.UI_BUTTON_CLICK)
    }
}

fun closeItem(language: String): ItemStack = MenuHeads.CROSS.clone().apply {
    displayName(SurfTranslationsApi.translate(language, "spawn-trader.menu.close"))
}
