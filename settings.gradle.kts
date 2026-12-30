pluginManagement {
    val kotlin_version = providers.gradleProperty("kotlin_version").get()
    val loom_version = providers.gradleProperty("loom_version").get()
    val moddev_version = providers.gradleProperty("moddev_version").get()
    plugins {
        id("org.jetbrains.kotlin.jvm") version kotlin_version
        id("fabric-loom") version loom_version
        id("net.neoforged.moddev") version moddev_version
    }
    repositories {
        maven("https://maven.fabricmc.net/")
        maven("https://maven.neoforged.net/releases")
        maven("https://maven.muon.rip/releases")
        maven("https://maven.msrandom.net/repository/cloche/")
        maven("https://libraries.minecraft.net")
        mavenCentral()
        gradlePluginPortal()
    }
}

rootProject.name = "roleplay-status"
val target = providers.gradleProperty("minecraftTarget").getOrElse("1.21.1")
require(target in setOf("1.20.1", "1.21.1", "26.3", "26.4", "26.4.1"))
if (target == "1.21.1") include("fabric", "neoforge")
else rootProject.buildFileName = "ports.gradle.kts"
