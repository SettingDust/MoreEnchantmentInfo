import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.*
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    idea
    kotlin("jvm")
    id("cloche.standard")
}

group = "settingdust.more_enchantment_info"
base { archivesName.set(providers.gradleProperty("archive_name")) }

// Cloche copies registered mixins in addition to the files in the resource directories.
tasks.withType<ProcessResources>().configureEach {
    filesMatching("*.mixins.json") { duplicatesStrategy = DuplicatesStrategy.EXCLUDE }
}

val moduleId = property("id").toString()
val sourcesUrl = property("source").toString()

repositories {
    exclusiveContent {
        forRepository { maven("https://maven.blamejared.com/") }
        filter {
            includeGroup("mezz.jei")
            includeGroup("net.mezzdev.config")
        }
    }
    maven("https://raw.githubusercontent.com/settingdust/maven/main/repository/") {
        content { includeGroup("settingdust.preloading_tricks") }
    }
    maven("https://maven.lenni0451.net/snapshots/") { content { includeGroupAndSubgroups("net.lenni0451") } }
    maven("https://maven.su5ed.dev/releases") {
        content {
            includeGroupAndSubgroups("dev.su5ed.sinytra")
            includeGroupAndSubgroups("org.sinytra")
        }
    }
    maven("https://maven.sinytra.org/") { content { includeGroupAndSubgroups("org.sinytra") } }
}

data class GameVersion(
    val mc: String,
    val java: Int,
    val parchment: String?,
    val api: String,
    val forgeLoader: String,
    val klf: String,
    val minimum: String,
    val before: String? = null,
)

val mc20 = GameVersion("1.20.1", 17, "2023.09.03", "0.92.13", "47.4.29", "2.0+forge", "1.20.1", "1.21")
val mc21 = GameVersion("1.21.1", 21, "2024.11.17", "0.116.19", "21.1.268", "3.0+neoforge", "1.21", "26")
val mc26 = GameVersion("26.1.2", 25, null, "0.155.5", "26.1.2.130", "3.1+neoforge", "26.1")

val jei = multiversionDependencies.create("jei") {
    group = "mezz.jei"
    resolve(
        artifact = { loader, mc -> "jei-$mc-${loader.name}" },
        version = { _, mc ->
            when (mc) {
                mc20.mc -> "15.75.0.244"
                mc21.mc -> "19.76.1.484"
                mc26.mc -> "29.54.0.123"
                else -> null
            }
        },
    )
}

// Each version number on Modrinth has separate uploads for the two loaders.
fun devMod(slug: String, vararg releases: Pair<GameVersion, Pair<String, String>>) =
    multiversionDependencies.create(slug) {
        group = "maven.modrinth"
        resolve(version = { loader, mc ->
            val ids = releases.firstOrNull { it.first.mc == mc }?.second
            if (loader == MinecraftModLoader.fabric) ids?.first else ids?.second
        })
    }

val descriptions = devMod("enchantment-descriptions",
    mc20 to ("YWWrhjUf" to "OPgBRfTQ"), // 17.1.21
    mc21 to ("JvXctr2t" to "2J8rg8A0"), // 21.1.8
    mc26 to ("qmDEL4fc" to "aHC98TCY"), // 26.1.2.1
)
val bookshelf = devMod("bookshelf-lib",
    mc20 to ("A4nZEDyK" to "7eS5OIHj"), // 20.2.15
    mc21 to ("kpkjWpa5" to "1sdJl7J1"), // 21.1.81
    mc26 to ("lWvMPtGa" to "SdYuFnrZ"), // 26.1.2.4
)
val prickle = devMod("prickle",
    mc21 to ("Ef7P6Rb7" to "EE1FHDyD"), // 21.1.11
    mc26 to ("oquULkHC" to "ywGyeUem"), // 26.1.2.2
)

fun SourceSet.bytecode(release: Int) {
    tasks.named<JavaCompile>(compileJavaTaskName) { options.release.set(release) }
    tasks.named<KotlinCompile>(getCompileTaskName("kotlin")) {
        compilerOptions.jvmTarget.set(JvmTarget.fromTarget(release.toString()))
    }
}

fun MinecraftTarget.platform(game: GameVersion) {
    minecraftVersion.set(game.mc)
    sourceSet.bytecode(game.java)
    game.parchment?.let { date -> mappings { official(); parchment(date) } }
    if (this is FabricTarget) {
        // Legacy API refmaps use intermediary names; 26.1 has no mappings archive.
        mixinPreapplication.set(false)
        loaderVersion.set("0.20.1")
        includedClient()
        fabricApi(project, "${game.api}+${game.mc}")
        languageSupport(project, "net.fabricmc:fabric-language-kotlin:1.13.11+kotlin.2.3.21")
    } else {
        // NeoForge ships package-info inside its mixin package; let the game apply it.
        if (this is NeoforgeTarget) mixinPreapplication.set(false)
        loaderVersion.set(game.forgeLoader)
        languageSupport(project, "dev.nyon:KotlinLangForge:2.11.2-k2.3.21-${game.klf}")
    }
}

fun MinecraftTarget.release(game: GameVersion) {
    platform(game)
    tasks.named<ProcessResources>(sourceSet.processResourcesTaskName) {
        from("icon.png") { into("assets/$moduleId") }
    }
    metadata.dependency {
        modId.set("minecraft")
        version {
            start.set(game.minimum)
            if (this@release !is NeoforgeTarget) game.before?.let { end.set(it) }
        }
    }
    val target = this
    dependencies { modImplementation(target, project, jei) }
    if (this is ForgeLikeTarget) {
        // Only JEI mixins are Java; they use neither class extensions nor mapped MC selectors.
        tasks.named<JavaCompile>(sourceSet.compileJavaTaskName) { options.compilerArgs.add("-proc:none") }
        metadata.dependency {
            modId.set("preloading_tricks")
            type.set(CommonMetadata.Dependency.Type.Recommended)
        }
        val variant = if (this is ForgeTarget) "LexForge" else "NeoForge"
        tasks.named<Jar>(jarTaskName) { manifest.attributes["ForgeVariant"] = variant }
    }
}

fun FabricTarget.fabricRelease(game: GameVersion, adapter: String) {
    release(game)
    metadata {
        entrypoint("main") {
            this.adapter.set("kotlin")
            value.set("$group.fabric.MoreEnchantmentInfoFabric::init")
        }
        entrypoint("client") {
            this.adapter.set("kotlin")
            value.set("$group.fabric.MoreEnchantmentInfoFabric::clientInit")
        }
        entrypoint("jei_mod_plugin") {
            this.adapter.set("kotlin")
            value.set("$group.$adapter.jei.JEIMoreEnchantmentInfo")
        }
    }
}

fun MinecraftTarget.development(game: GameVersion) {
    platform(game)
    minecraftDefaults(project)
    runs {
        client {
            jvmArguments("-Dmixin.debug.verbose=true", "-Dmixin.debug.export=true", "-Dclasstransform.dumpClasses=true")
        }
    }
    val target = this
    dependencies {
        modRuntimeOnly(target, project, jei)
        modRuntimeOnly(target, project, descriptions)
        modRuntimeOnly(target, project, bookshelf)
        if (game != mc20) modRuntimeOnly(target, project, prickle)
    }
    val preloading = if (this is ForgeLikeTarget) "settingdust.preloading_tricks:PreloadingTricks:3.5.13" else null
    developmentTarget(project, preloadingTricks = preloading) { runtimeFinal() }
}

cloche {
    metadata {
        modId.set(moduleId)
        name.set(project.property("name").toString())
        description.set(project.property("description").toString())
        license.set("Apache License 2.0")
        icon.set("assets/$moduleId/icon.png")
        sources.set(sourcesUrl)
        issues.set("$sourcesUrl/issues")
        author(project.property("author").toString())
    }

    val rootCommon = common {}
    val shared = common("common:common") {
        sourceSet.bytecode(17)
        mixins.from(file("src/common/common/main/resources/$moduleId.mixins.json"))
        dependencies { compileOnly.add("org.spongepowered:mixin:0.8.7") }
    }
    val common20 = common("common:20.1") { dependsOn(shared); sourceSet.bytecode(17) }
    val common21 = common("common:21.1") { dependsOn(shared); sourceSet.bytecode(21) }
    val common26 = common("common:26.1") { dependsOn(shared); sourceSet.bytecode(25) }
    val fabricShared = common("fabric:common") { dependsOn(shared); sourceSet.bytecode(17) }
    val neoShared = common("neoforge:game:common") {
        dependsOn(shared)
        sourceSet.bytecode(21)
        mixins.from(file("src/neoforge/game/common/main/resources/$moduleId.neoforge.mixins.json"))
    }

    val fabric20 = fabric("fabric:20.1") {
        dependsOn(common20, fabricShared)
        fabricRelease(mc20, "v20")
    }
    val fabric21 = fabric("fabric:21.1") {
        dependsOn(common21, fabricShared)
        fabricRelease(mc21, "v21")
    }
    val fabric26 = fabric("fabric:26.1") {
        dependsOn(common26, fabricShared)
        fabricRelease(mc26, "v26")
    }
    val forge20 = forge("forge:game") {
        dependsOn(common20)
        release(mc20)
        mixins.from(file("src/forge/game/main/resources/$moduleId.forge.mixins.json"))
        dependencies {
            implementation.add("org.spongepowered:mixin:0.8.7")
            compileOnly.add("io.github.llamalad7:mixinextras-common:0.5.5")
            implementation.add("io.github.llamalad7:mixinextras-forge:0.5.5")
        }
    }
    val neo21 = neoforge("neoforge:game:21.1") {
        dependsOn(common21, neoShared)
        release(mc21)
    }
    val neo26 = neoforge("neoforge:game:26.1") {
        dependsOn(common26, neoShared)
        release(mc26)
    }

    packaging(dev = true) {
        val fabric = fabricContainer("fabricBundle") {
            id = "${moduleId}_container"
            minimumLoader = "0.18"
            minimumMinecraft = mc20.mc
            members(fabric26, fabric21, fabric20)
        }
        fabric.compatibility = MinecraftRange(mc20.mc, mc26.mc)
        val forge = container("forgeBundle", MinecraftModLoader.forge) {
            includeTarget(forge20)
            contents { manifest.attributes["FMLModType"] = "GAMELIBRARY" }
        }
        // NeoForge loads a single mod with both version adapters and the 1.21+ descriptor.
        val merged = container("neoforgeMerged", MinecraftModLoader.neoforge) {
            // Keep shared classes at Java 21; only the 26.x adapters require Java 25.
            embedTarget(neo26) {
                include("**/v26/**", "META-INF/services/**", "META-INF/*.kotlin_module",
                    "META-INF/accesstransformer.cfg", "$moduleId.26_1.mixins.json")
            }
            embedTarget(neo21)
        }
        val neo = container("neoforgeBundle", MinecraftModLoader.neoforge) {
            compatibility = MinecraftRange(mc21.mc, mc26.mc)
            includePart(merged, project.group.toString(), "${project.name}-neoforge-merged", project.version.toString())
            contents { manifest.attributes["FMLModType"] = "GAMELIBRARY" }
        }
        finalJar { parts(fabric, forge, neo) }
    }

    fabric("version:fabric:20.1") { development(mc20) }
    fabric("version:fabric:21.1") { development(mc21) }
    fabric("version:fabric:26.1") { development(mc26) }
    forge("version:forge:20.1") { development(mc20) }
    neoforge("version:neoforge:21.1") { development(mc21) }
    neoforge("version:neoforge:26.1") { development(mc26) }
    targets.filter { it.name.startsWith("version:") }.forEach { it.dependsOn.remove(rootCommon) }
}

tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("runVersion")) doFirst { workingDir.mkdirs() }
}

// Retain legacy command lines while the standard plugin owns all archive outputs.
tasks.register("shadowMergedJar") { dependsOn("finalJar") }
tasks.register("shadowMergedDevJar") { dependsOn("finalDevJar") }
tasks.register("shadowSourcesJar") { dependsOn("finalSourcesJar") }
