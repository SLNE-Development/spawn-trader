import dev.slne.surf.api.gradle.util.registerRequired

plugins {
    id("dev.slne.surf.api.gradle.paper-plugin") version "+"
}

group = "dev.slne.surf.spawntrader"
version = findProperty("version") as String

dependencies {
    compileOnly("dev.slne.surf.npc:surf-npc-api:+")
    compileOnly(libs.surf.core.api.paper)

    testImplementation(libs.surf.core.i18n)
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

surfPaperPluginApi {
    mainClass("dev.slne.surf.spawntrader.PaperMain")
    generateLibraryLoader(false)
    foliaSupported(true)

    authors.add("red")

    serverDependencies {
        registerRequired("surf-npc-paper")
        registerRequired("surf-core-paper")
    }
}
