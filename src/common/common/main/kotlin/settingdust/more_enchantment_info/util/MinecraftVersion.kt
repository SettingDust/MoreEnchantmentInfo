package settingdust.more_enchantment_info.util

import java.lang.module.ModuleDescriptor.Version

private val releaseName = Regex("[0-9]+(?:[.][0-9]+)*")

enum class MinecraftVersion(start: String, endExclusive: String? = null) {
    V1201("1.20.1"),
    V1211("1.21", "1.22"),
    V26_1("26.1", "26.4"),
    V26_4("26.4", "26.5");

    private val first = Version.parse(start)
    private val end = endExclusive?.let(Version::parse)

    private fun matches(version: Version) =
        if (end == null) version == first else version >= first && version < end

    fun isCurrent() = current == this

    fun requireCurrent() {
        check(isCurrent()) { "Expected Minecraft $this, got $currentVersionName" }
    }

    companion object {
        private val currentVersionName by lazy { MinecraftVersionNameProvider.currentVersionName() }
        val current: MinecraftVersion by lazy { of(currentVersionName) }

        fun of(name: String): MinecraftVersion {
            require(releaseName.matches(name)) { "Expected a Minecraft release version: $name" }
            val version = Version.parse(name)
            return entries.singleOrNull { it.matches(version) }
                ?: throw IllegalArgumentException("No unique adapter for Minecraft $name")
        }

        fun is26() = current == V26_1 || current == V26_4

        fun require26() {
            check(is26()) { "Expected Minecraft 26.x, got $currentVersionName" }
        }
    }
}

interface MinecraftVersionNameProvider {
    companion object : MinecraftVersionNameProvider by ServiceLoaderUtil.findService()

    fun currentVersionName(): String
}
