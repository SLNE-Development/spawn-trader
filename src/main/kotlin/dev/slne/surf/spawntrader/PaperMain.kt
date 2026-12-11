package dev.slne.surf.spawntrader

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.slne.surf.spawntrader.command.spawnTraderCommand
import dev.slne.surf.spawntrader.config.SpawnTraderConfig
import dev.slne.surf.spawntrader.gui.spawnTraderView
import dev.slne.surf.spawntrader.gui.tradeBuyView
import dev.slne.surf.spawntrader.listener.NpcInteractListener
import dev.slne.surf.spawntrader.listener.TraderClockInteractListener
import dev.slne.surf.spawntrader.papi.PapiExpansion
import dev.slne.surf.spawntrader.schedule.TimeTask
import dev.slne.surf.spawntrader.service.traderVisibilityService
import dev.slne.surf.spawntrader.util.TRANSLATION_NAMESPACE
import dev.slne.surf.api.paper.event.register
import dev.slne.surf.api.paper.hook.papi.SurfPaperPAPIHook
import dev.slne.surf.api.paper.inventory.framework.register
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import org.bukkit.plugin.java.JavaPlugin

val plugin = JavaPlugin.getPlugin(PaperMain::class.java)

class PaperMain : SuspendingJavaPlugin() {
    override suspend fun onLoadAsync() {
        SpawnTraderConfig.init()
        registerTranslations()
        spawnTraderView.register()
        tradeBuyView.register()
    }

    override suspend fun onEnableAsync() {
        SurfPaperPAPIHook.register(PapiExpansion)

        spawnTraderCommand()

        NpcInteractListener.register()
        TraderClockInteractListener.register()

        // The first run sees a new day and spawns the trader if today is one of his days.
        TimeTask.start()
    }

    override suspend fun onDisableAsync() {
        TimeTask.stop()
        traderVisibilityService.despawnAll()
    }

    private fun registerTranslations() {
        when (val result = SurfTranslationsApi.registerTranslations(TRANSLATION_NAMESPACE, javaClass.classLoader)) {
            is TranslationRegistration.Registered ->
                result.warnings.forEach { logger.warning("Translation problem: $it") }

            else -> logger.severe("Translations of $TRANSLATION_NAMESPACE not registered: $result")
        }
    }
}
