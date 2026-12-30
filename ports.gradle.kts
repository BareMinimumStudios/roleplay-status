plugins {
    kotlin("jvm") version "2.4.10"
    id("earth.terrarium.cloche") version "0.19.13"
}

val mc = providers.gradleProperty("minecraftTarget").get()
val modern = mc != "1.20.1"
val jdk = if (modern) 25 else 17
val suffix = mc.replace(".", "")
val other = if (modern) "neoforge" else "forge"
data class Platform(val api: String, val neo: String, val fabricConfig: String, val otherConfig: String)
val versionsForGame = when(mc) {
    "1.20.1" -> Platform("0.92.12", "", "JHYH0fYB", "53kg5uoF")
    "26.3" -> Platform("0.168.0", "26.3.0.119", "YkOumqzV", "FS7j9uST")
    "26.4" -> Platform("0.169.4", "26.4.0.34-beta", "y3gu5Fw4", "JFuqSmSX")
    "26.4.1" -> Platform("0.170.1", "26.4.1.5-beta", "y3gu5Fw4", "JFuqSmSX")
    else -> error("Unsupported version: $mc")
}
val fapi = "${versionsForGame.api}+$mc"
val flk = "1.14.4+kotlin.2.5.0"
val kff = if (modern) "6.7.0" else "4.13.0"
val patchedCommands = mc == "26.4" || mc == "26.4.1"
val remnantVersion = providers.gradleProperty("remnant_version").get()
val remFab = "maven.modrinth:oLPaySSb:$remnantVersion+$mc-fabric"
val remOther = "maven.modrinth:oLPaySSb:$remnantVersion+$mc-$other"
group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("mod_version").get().substringBefore("+") + "+" + mc
layout.buildDirectory.set(layout.projectDirectory.dir("build/$mc"))

repositories {
    cloche.librariesMinecraft()
    mavenCentral()
    cloche { main(); mavenFabric(); if (modern) { mavenNeoforgedMeta(); mavenNeoforged() } else mavenForge() }
    maven("https://thedarkcolour.github.io/KotlinForForge/") { content { includeGroup("thedarkcolour") } }
    exclusiveContent { forRepository { maven("https://api.modrinth.com/maven") }; filter { includeGroup("maven.modrinth") } }
}
cloche {
    metadata {
        modId = "roleplay_status"
        name = "Roleplay Status & Essentials"
        description = "Character names, proximity chat, status badges, dice and waypoints."
        icon = "assets/roleplay_status/icon.png"
        license = "BML-1.1"
        author("Bare Minimum Studios")
        url = "https://modrinth.com/mod/roleplay-status"
        dependencies {
            dependency { modId = "minecraft"; version { start = mc; end = when(mc) { "1.20.1" -> "1.20.2"; "26.4.1" -> "26.4.2"; else -> "$mc.1" }; endExclusive = true } }
            dependency { modId = "fzzy_config"; version("0.7.7") }
        }
    }
    common {
        if (!modern) mappings { official() }
        mixins.from(if (modern) "src/main/resources/roleplay_status.mixins.json" else "ports/legacy/roleplay_status.mixins.json")
        sourceSet.resources.exclude("roleplay_status.mixins.json")
    }
    fabric("fabric:$mc") {
        minecraftVersion = mc
        loaderVersion = "0.20.1"
        includedClient()
        runs { server(); client() }
        dependencies {
            fabricApi(fapi.substringBefore('+'))
            modImplementation("net.fabricmc:fabric-language-kotlin:$flk")
            modImplementation("maven.modrinth:hYykXjDp:${versionsForGame.fabricConfig}")
            modImplementation(remFab); include(remFab)
        }
        metadata {
            dependencies {
                dependency { modId = "java"; version(jdk.toString()) }
                dependency { modId = "fabric-api"; version(fapi) }
                dependency { modId = "fabric-language-kotlin"; version(flk) }
            }
            entrypoint("main") { value.set("net.bms.roleplay_status.fabric.FabricEntrypoint") }
            entrypoint("client") { value.set("net.bms.roleplay_status.fabric.FabricClientEntrypoint") }
        }
    }
    if (modern) neoforge("neoforge:$mc") {
        minecraftVersion = mc
        loaderVersion = versionsForGame.neo
        runs { server(); client() }
        dependencies {
            modImplementation("thedarkcolour:kotlinforforge-neoforge:$kff")
            modImplementation("maven.modrinth:hYykXjDp:${versionsForGame.otherConfig}")
            modImplementation(remOther); include(remOther)
        }
        metadata {
            withToml { val t = asString(); val i = t.indexOf("logoFile ="); if (i >= 0) t.replace(i,i+8,"iconFile") }
            modLoader = "kotlinforforge"
            loaderVersion { start = kff }
            dependencies { dependency { modId = "kotlinforforge"; version(kff) } }
        }
    } else forge("forge:$mc") {
        minecraftVersion = mc
        loaderVersion = "47.4.20"
        runs { server(); client() }
        dependencies {
            compileOnly("io.github.llamalad7:mixinextras-common:0.5.3")
            include("io.github.llamalad7:mixinextras-forge:0.5.3")
            modImplementation("thedarkcolour:kotlinforforge:$kff")
            modImplementation("maven.modrinth:hYykXjDp:${versionsForGame.otherConfig}")
            modImplementation(remOther); include(remOther)
        }
        metadata {
            modLoader = "kotlinforforge"
            loaderVersion { start = kff }
            dependencies {
                dependency { modId = "forge"; version("47.4.20") }
                dependency { modId = "kotlinforforge"; version(kff) }
            }
        }
    }
}
tasks.matching { it.name.startsWith("accessWidenFabric1201") }.configureEach { dependsOn("generateFabric1201MappingsArtifact") }
val generated = layout.buildDirectory.dir("port")
val generatePort = tasks.register<Exec>("generatePort") {
    inputs.dir("src/main")
    inputs.dir("src/test/java")
    inputs.dir("fabric/src")
    inputs.dir("neoforge/src")
    inputs.files(fileTree("scripts") { include("*.py") })
    inputs.dir("ports")
    outputs.dir(generated)
    commandLine(if (System.getProperty("os.name").startsWith("Windows")) "python" else "python3", "scripts/port.py", mc)
}
sourceSets.main {
    java.setSrcDirs(emptyList<String>())
    resources.setSrcDirs(listOf(generated.map { it.dir("resources") }))
}
kotlin {
    jvmToolchain(jdk)
    sourceSets.named("main") { kotlin.setSrcDirs(emptyList<String>()) }
    for (loader in listOf("fabric", other)) {
        dependencies.add(project.sourceSets.getByName("$loader$suffix").compileOnlyConfigurationName, "net.luckperms:api:5.4")
        val dirs = listOf("common", loader).flatMap { part -> listOf(generated.map { it.dir(part) }, "ports/"+(if (modern) "modern" else "legacy")+"/"+part) }
        sourceSets.named("$loader$suffix") {
            kotlin.setSrcDirs(dirs)
            if (patchedCommands) kotlin.srcDir("ports/26.4/common")
        }
        project.sourceSets.named("$loader$suffix") { java.setSrcDirs(dirs) }
    }
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach { dependsOn(generatePort) }
tasks.withType<JavaCompile>().configureEach { dependsOn(generatePort) }
tasks.withType<ProcessResources>().configureEach {
    dependsOn(generatePort)
    from("LICENSE")
    if (name == "processForge1201Resources") from("ports/legacy/pack.mcmeta")
}

// Run the Java test suite against the target's named Fabric classes.
val named = sourceSets.named("fabric$suffix")
sourceSets.test {
    java.setSrcDirs(listOf(generated.map { it.dir("tests") }))
    compileClasspath += named.get().output + named.get().compileClasspath
    runtimeClasspath += named.get().output + named.get().runtimeClasspath
}
dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.12.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.12.2")
}
tasks.test {
    useJUnitPlatform()
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(jdk)) })
}
