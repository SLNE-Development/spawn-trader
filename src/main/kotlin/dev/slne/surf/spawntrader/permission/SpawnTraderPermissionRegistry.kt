package dev.slne.surf.spawntrader.permission

import dev.slne.surf.api.paper.permission.PermissionRegistry

object SpawnTraderPermissionRegistry : PermissionRegistry() {
    const val BASE = "surf.spawntrader"
    private const val COMMAND_BASE = "$BASE.command"

    val COMMAND = create(COMMAND_BASE)
    val COMMAND_STATUS = create("$COMMAND_BASE.status")
    val COMMAND_SKIP = create("$COMMAND_BASE.skip")
    val COMMAND_RELOAD = create("$COMMAND_BASE.reload")
}
