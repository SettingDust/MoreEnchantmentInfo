import cloche.standard.*
import earth.terrarium.cloche.api.attributes.MinecraftModLoader
import earth.terrarium.cloche.api.metadata.CommonMetadata
import earth.terrarium.cloche.api.target.*
import java.lang.module.ModuleDescriptor.Version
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
    maven("https://maven.shedaniel.me/") { content { includeModule("me.shedaniel.cloth", "basic-math") } }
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
val mc264 = GameVersion("26.4", 25, null, "0.169.4", "26.4.0.33-beta", "3.1+neoforge", "26.4")

val jei = multiversionDependencies.create("jei") {
    group = "mezz.jei"
    resolve(
        artifact = { loader, mc -> "jei-$mc-${loader.name}" },
        version = { _, mc ->
            when (mc) {
                mc20.mc -> "15.75.0.244"
                mc21.mc -> "19.76.1.484"
                mc26.mc -> "29.54.0.123"
                mc264.mc -> "32.4.0.8"
                else -> null
            }
        },
    )
}

fun viewerMod(slug: String, vararg releases: Pair<GameVersion, String>, separator: String = "+") =
    multiversionDependencies.create(slug) {
        group = "maven.modrinth"
        resolve(version = { loader, mc ->
            releases.firstOrNull { it.first.mc == mc }?.second?.let { "$it$separator${loader.name}" }
        })
    }

// REI 26.3 is a compile-only baseline until a 26.4 release is available.
val rei = viewerMod("rei", mc20 to "12.1.785", mc21 to "16.0.799", mc26 to "26.1.819", mc264 to "26.3.825")
val architectury = viewerMod("architectury-api", mc20 to "9.2.14", mc21 to "13.0.12", mc26 to "20.2.19", mc264 to "23.2.3")
val clothConfig = viewerMod("cloth-config", mc20 to "11.1.165", mc21 to "15.0.166", mc26 to "26.1.170", mc264 to "26.4.173")
val emi = viewerMod("emi", mc20 to "1.1.24+${mc20.mc}", mc21 to "1.1.24+${mc21.mc}")
val rrv = viewerMod("rrv", mc26 to "9.0.4+${mc26.mc}", mc264 to "9.0.4+${mc264.mc}", separator = "-")

fun GameVersion.viewers() = listOf(jei, rei, if (this == mc26 || this == mc264) rrv else emi)

val selectedViewers = providers.gradleProperty("viewer").orElse("jei").get()
    .split(',').map { it.trim().lowercase() }.toSet().also { selection ->
        require(selection == setOf("none") || setOf("jei", "rei", "emi", "rrv").containsAll(selection)) {
            "Invalid -Pviewer=$selection: use jei, rei, emi, rrv (comma-separated), or none alone"
        }
    } - "none"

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
    // Apply mixins at runtime: legacy viewer refmaps and NeoForge package-info break preapplication.
    mixinPreapplication.set(false)
    sourceSet.bytecode(game.java)
    game.parchment?.let { date -> mappings { official(); parchment(date) } }
    if (this is FabricTarget) {
        loaderVersion.set("0.20.1")
        includedClient()
        fabricApi(project, "${game.api}+${game.mc}")
        languageSupport(project, "net.fabricmc:fabric-language-kotlin:1.13.11+kotlin.2.3.21")
    } else {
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
    dependencies {
        game.viewers().forEach { modCompileOnly(target, project, it) }
        modCompileOnly(target, project, architectury)
        modCompileOnly(target, project, clothConfig)
        compileOnly.add("me.shedaniel.cloth:basic-math:0.6.1")
    }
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
    if (this is NeoforgeTarget) {
        // Keep Cloche’s logoFile for 1.21 and supply the square icon for 26.x.
        val fields = buildString {
            append("\niconFile = \"assets/$moduleId/icon.png\"")
            // The merged mod retains the 1.21 descriptor.
            if (game == mc21) {
                append("\nrrv_client = \"settingdust.more_enchantment_info.v26.rrv.RRVMoreEnchantmentInfo\"")
            }
        }
        tasks.named(generateModsTomlTaskName) { inputs.property("extraModFields", fields) }
        metadata {
            withToml {
                val toml = asString()
                val mods = "[[mods]]"
                val start = toml.indexOf(mods)
                check(start >= 0) { "Missing NeoForge mod entry" }
                toml.insert(start + mods.length, fields)
            }
        }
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
        entrypoint("rei_client") { value.set("$group.$adapter.rei.REIMoreEnchantmentInfo") }
        if (game == mc26) {
            entrypoint("rrv_client") { value.set("$group.$adapter.rrv.RRVMoreEnchantmentInfo") }
        } else {
            entrypoint("emi") { value.set("$group.$adapter.emi.EmiMoreEnchantmentInfo") }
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
    val available = game.viewers().filterNot { game == mc264 && it == rei }.associateBy { it.name }
    val unsupported = selectedViewers - available.keys
    if (unsupported.isNotEmpty()) {
        // All targets are configured together; reject only the client actually launched.
        val clientTask = sourceSet.getTaskName("run", "client")
        val message = "Unsupported viewer(s) $unsupported for Minecraft ${game.mc}; available: ${available.keys}"
        if (gradle.startParameter.taskNames.any { it.substringAfterLast(':') == clientTask }) {
            throw GradleException(message)
        }
        tasks.withType<JavaExec>().configureEach {
            if (name == clientTask) doFirst { throw GradleException(message) }
        }
    }
    dependencies {
        selectedViewers.mapNotNull { available[it] }.forEach { modRuntimeOnly(target, project, it) }
        if ("rei" in selectedViewers) {
            modRuntimeOnly(target, project, architectury)
            modRuntimeOnly(target, project, clothConfig)
            runtimeOnly.add("me.shedaniel.cloth:basic-math:0.6.1")
        }
        if (game != mc264) {
            modRuntimeOnly(target, project, descriptions)
            modRuntimeOnly(target, project, bookshelf)
            if (game != mc20) modRuntimeOnly(target, project, prickle)
        }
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
    // Only classes are merged from later members. Keep resources and SPI declarations in common26.
    fun apiSource26(name: String) = common("common:$name") {
        dependsOn(common26)
        sourceSet.bytecode(25)
        val resources = sourceSet.resources.files
        require(resources.isEmpty()) {
            "API source $name must be code-only; move resources to common:26.1: $resources"
        }
    }
    val atlas = variantsOf("26.1" to apiSource26("atlas-26.1"), "26.4" to apiSource26("26.4"))
    val screen = variantsOf("26.1" to apiSource26("screen-26.1"), "26.2" to apiSource26("26.2"))
    val minecraftApi = variantsOf("1.20.1" to common20, "1.21" to common21, "26.1" to common26)
    val minecraftSources = minecraftApi + atlas + screen
    fun sourcesFor(target: MinecraftTarget) = minecraftSources.forVersion(target.minecraftVersion.get())

    val fabricShared = common("fabric:common") { dependsOn(shared); sourceSet.bytecode(17) }
    val neoShared = common("neoforge:game:common") {
        dependsOn(shared)
        sourceSet.bytecode(21)
        mixins.from(file("src/neoforge/game/common/main/resources/$moduleId.neoforge.mixins.json"))
    }

    val fabric20 = fabric("fabric:20.1") {
        dependsOn(fabricShared, *minecraftSources.forVersion(mc20.mc).toTypedArray())
        fabricRelease(mc20, "v20")
    }
    val fabric21 = fabric("fabric:21.1") {
        dependsOn(fabricShared, *minecraftSources.forVersion(mc21.mc).toTypedArray())
        fabricRelease(mc21, "v21")
    }
    val fabric26 = fabric("fabric:26.1") {
        dependsOn(fabricShared, *minecraftSources.forVersion(mc26.mc).toTypedArray())
        fabricRelease(mc26, "v26")
    }
    val forge20 = forge("forge:game") {
        dependsOn(*minecraftSources.forVersion(mc20.mc).toTypedArray())
        release(mc20)
        mixins.from(file("src/forge/game/main/resources/$moduleId.forge.mixins.json"))
        dependencies {
            implementation.add("org.spongepowered:mixin:0.8.7")
            compileOnly.add("io.github.llamalad7:mixinextras-common:0.5.5")
            implementation.add("io.github.llamalad7:mixinextras-forge:0.5.5")
        }
    }
    val neo21 = neoforge("neoforge:game:21.1") {
        dependsOn(neoShared, *minecraftSources.forVersion(mc21.mc).toTypedArray())
        release(mc21)
    }
    val neo26 = neoforge("neoforge:game:26.1") {
        dependsOn(neoShared, *minecraftSources.forVersion(mc26.mc).toTypedArray())
        release(mc26)
    }

    val fabric264 = fabric("fabric:26.4") {
        dependsOn(fabricShared, *minecraftSources.forVersion(mc264.mc).toTypedArray())
        sourceSet.kotlin.srcDir("src/fabric/26.1/main/kotlin")
        release(mc264)
    }
    val neo264 = neoforge("neoforge:game:26.4") {
        dependsOn(neoShared, *minecraftSources.forVersion(mc264.mc).toTypedArray())
        sourceSet.kotlin.srcDir("src/neoforge/game/26.1/main/kotlin")
        release(mc264)
    }

    // Keep the first member’s metadata and services. Each loader owns its own set of supplied classes.
    fun merge26(loaderShared: SourceSet, base: MinecraftTarget, vararg additions: MinecraftTarget) {
        val versions = (listOf(base) + additions).map { Version.parse(it.minecraftVersion.get()) }
        require(versions.zipWithNext().all { (previous, next) -> previous < next }) {
            "Expected strictly increasing Minecraft versions for ${base.name}: $versions"
        }
        val supplied = sourcesFor(base).toMutableSet()
        for (member in additions) {
            val selected = sourcesFor(member)
            val repeated = selected.filter { it in supplied }.map { it.sourceSet }
            tasks.named<Jar>(base.jarTaskName) {
                from(member.sourceSet.output) {
                    include("**/*.class")
                    excludeClassesFrom(shared.sourceSet, loaderShared, base.sourceSet, *repeated.toTypedArray())
                }
            }
            supplied.addAll(selected)
        }
    }
    merge26(fabricShared.sourceSet, fabric26, fabric264)
    merge26(neoShared.sourceSet, neo26, neo264)

    packaging(dev = true) {
        val fabric = fabricContainer("fabricBundle") {
            id = "${moduleId}_container"
            minimumLoader = "0.18"
            minimumMinecraft = mc20.mc
            members(fabric26, fabric21, fabric20)
        }
        fabric.compatibility = MinecraftRange(mc20.mc, mc264.mc)
        val forge = container("forgeBundle", MinecraftModLoader.forge) {
            includeTarget(forge20)
            contents { manifest.attributes["FMLModType"] = "GAMELIBRARY" }
        }
        // NeoForge loads a single mod with both version adapters and the 1.21+ descriptor.
        val merged = container("neoforgeMerged", MinecraftModLoader.neoforge) {
            // Keep shared classes at Java 21; only the 26.x adapters require Java 25.
            embedTarget(neo26) {
                excludeClassesFrom(shared.sourceSet, neoShared.sourceSet)
                include("**/*.class", "assets/$moduleId/textures/gui/v26/**", "META-INF/services/**", "META-INF/*.kotlin_module",
                    "META-INF/accesstransformer.cfg", "$moduleId.26_1.mixins.json")
            }
            embedTarget(neo21)
        }
        val neo = container("neoforgeBundle", MinecraftModLoader.neoforge) {
            compatibility = MinecraftRange(mc21.mc, mc264.mc)
            includePart(merged, project.group.toString(), "${project.name}-neoforge-merged", project.version.toString())
            contents { manifest.attributes["FMLModType"] = "GAMELIBRARY" }
        }
        finalJar { parts(fabric, forge, neo) }
    }

    fabric("version:fabric:20.1") { development(mc20) }
    fabric("version:fabric:21.1") { development(mc21) }
    fabric("version:fabric:26.1") { development(mc26) }
    fabric("version:fabric:26.4") { development(mc264) }
    forge("version:forge:20.1") { development(mc20) }
    neoforge("version:neoforge:21.1") { development(mc21) }
    neoforge("version:neoforge:26.1") { development(mc26) }
    neoforge("version:neoforge:26.4") { development(mc264) }
    targets.filter { it.name.startsWith("version:") }.forEach { it.dependsOn.remove(rootCommon) }
}

// Cloche omits source sets ending in Test from the published sources.
val versionChecks = sourceSets.create("versionTest") {
    java.srcDir("tests")
}
dependencies {
    add(versionChecks.implementationConfigurationName, sourceSets["fabric201"].output)
    add(versionChecks.implementationConfigurationName, kotlin("stdlib"))
}

val minecraftVersionTest by tasks.registering(JavaExec::class) {
    group = "verification"
    description = "Check Minecraft version ranges and provider selection."
    classpath = versionChecks.runtimeClasspath
    mainClass.set("MinecraftVersionTest")
}
tasks.check { dependsOn(minecraftVersionTest) }

tasks.withType<JavaExec>().configureEach {
    if (name.startsWith("runVersion")) doFirst { workingDir.mkdirs() }
}

// Retain legacy command lines while the standard plugin owns all archive outputs.
tasks.register("shadowMergedJar") { dependsOn("finalJar") }
tasks.register("shadowMergedDevJar") { dependsOn("finalDevJar") }
tasks.register("shadowSourcesJar") { dependsOn("finalSourcesJar") }
