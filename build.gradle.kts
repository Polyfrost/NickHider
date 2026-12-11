plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT"
    id("ploceus") version "1.19-SNAPSHOT"
}

val modId = property("mod_id") as String
val modVersion = property("mod_version") as String
val minecraftVersion = property("minecraft_version") as String
val javaVersion = property("java_version") as String
val oneconfigVersion = property("oneconfig_version") as String
val oslVersion = property("osl_version") as String

version = modVersion
group = property("base_group") as String
base.archivesName.set("${property("mod_name")}-${minecraftVersion}_ornithe")

ploceus {
    setIntermediaryGeneration(2)
}

loom {
    runConfigs.remove(runConfigs["server"])
}

repositories {
    mavenCentral()
    google()
    maven("https://repo.polyfrost.org/releases")
    maven("https://repo.polyfrost.org/snapshots")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    mappings(ploceus.mcpMappings("stable", "1.8.9", "22"))
    modImplementation("net.fabricmc:fabric-loader:${property("fabric_loader_version")}")
    ploceus.dependOsl(oslVersion)

    modImplementation("org.polyfrost.oneconfig:$minecraftVersion-ornithe:$oneconfigVersion")
}

tasks.processResources {
    val props = mapOf(
        "mod_id" to modId,
        "mod_version" to modVersion,
        "minecraft_version" to minecraftVersion,
        "java_version" to javaVersion,
        "oneconfig_version" to oneconfigVersion,
    )
    inputs.properties(props)
    filesMatching(listOf("fabric.mod.json", "mixins.nickhider.json")) {
        expand(props)
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion.toInt()
}

configurations.configureEach {
    exclude(group = "pl.tomgirl")
}
