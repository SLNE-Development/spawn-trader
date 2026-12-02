package dev.slne.spawn.trader

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.slne.spawn.trader.command.spawnTraderCommand
import dev.slne.spawn.trader.gui.SpawnTraderView
import dev.slne.spawn.trader.listener.NpcInteractListener
import dev.slne.spawn.trader.listener.TraderClockInteractListener
import dev.slne.spawn.trader.papi.PapiExpansion
import dev.slne.spawn.trader.service.traderVisibilityService
import dev.slne.spawn.trader.task.TimeTask
import dev.slne.spawn.trader.util.TRANSLATION_NAMESPACE
import dev.slne.surf.api.paper.event.register
import dev.slne.surf.api.paper.hook.papi.SurfPaperPAPIHook
import dev.slne.surf.api.paper.inventory.framework.viewFrame
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import org.bukkit.plugin.java.JavaPlugin

val plugin = JavaPlugin.getPlugin(PaperMain::class.java)

class PaperMain : SuspendingJavaPlugin() {
    override suspend fun onLoadAsync() {
        registerTranslations()
        viewFrame.with(SpawnTraderView)
    }

    override suspend fun onEnableAsync() {
        traderVisibilityService.create()
        SurfPaperPAPIHook.register(PapiExpansion)

        spawnTraderCommand()

        NpcInteractListener.register()
        TraderClockInteractListener.register()
        TimeTask.create()
    }

    override suspend fun onDisableAsync() {
        TimeTask.dismount()
    }

    private fun registerTranslations() {
        when (val result = SurfTranslationsApi.registerTranslations(TRANSLATION_NAMESPACE, javaClass.classLoader)) {
            is TranslationRegistration.Registered ->
                result.warnings.forEach { logger.warning("Translation problem: $it") }

            else -> logger.severe("Translations of $TRANSLATION_NAMESPACE not registered: $result")
        }
    }
}
