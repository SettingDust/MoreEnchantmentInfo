package settingdust.more_enchantment_info.util

import java.lang.module.ModuleDescriptor.Version

private val releaseName = Regex("[0-9]+(?:[.][0-9]+)*")

private fun parseRelease(name: String): Version {
    require(releaseName.matches(name)) { "Expected a Minecraft release version: $name" }
    return Version.parse(name)
}

enum class MinecraftVersion(val range: Range) {
    V1201(Range.exact("1.20.1")),
    V1211(Range.between("1.21", "1.22")),
    V26_1(Range.between("26.1", "26.2")),
    V26_2(Range.between("26.2", "26.4")),
    V26_4(Range.between("26.4", "26.5"));

    val versionPrefix: String get() = range.start.toString()

    fun matches(versionName: String): Boolean = range.matches(versionName)

    fun isCurrent(): Boolean = current == this

    fun requireCurrent() {
        check(isCurrent()) {
            "Expected Minecraft version $this, got $current ($currentVersionName)"
        }
    }

    class Range private constructor(val start: Version, private val endExclusive: Version?, private val exact: Boolean) {
        init {
            require(endExclusive == null || start < endExclusive) { "Empty Minecraft range: $this" }
        }

        fun matches(name: String) = releaseName.matches(name) && Version.parse(name) in this

        fun isCurrent() = matches(currentVersionName)

        fun requireCurrent() {
            check(isCurrent()) { "Expected Minecraft $this, got $currentVersionName" }
        }

        operator fun contains(version: Version): Boolean =
            if (exact) version.compareTo(start) == 0
            else version >= start && (endExclusive == null || version < endExclusive)

        internal fun priorityAgainst(other: Range): Int = compareValuesBy(this, other, Range::start, Range::exact)

        override fun toString() = if (exact) start.toString() else "[$start,${endExclusive ?: ""})"

        companion object {
            fun exact(version: String) = Range(parseRelease(version), null, true)
            fun since(start: String) = Range(parseRelease(start), null, false)
            fun between(start: String, endExclusive: String) =
                Range(parseRelease(start), parseRelease(endExclusive), false)
        }
    }

    companion object {
        val V26 = Range.between("26.1", "26.5")

        val currentVersionName: String by lazy {
            MinecraftVersionNameProvider.currentVersionName()
        }

        val current: MinecraftVersion by lazy { of(currentVersionName) }

        fun of(versionName: String) = select(versionName, entries, MinecraftVersion::range)

        fun <T : Any> select(versionName: String, candidates: Iterable<T>, rangeOf: (T) -> Range): T {
            val version = parseRelease(versionName)
            val ranges = candidates.map { it to rangeOf(it) }
            val applicable = ranges.filter { version in it.second }
            val best = applicable.maxWithOrNull { a, b -> a.second.priorityAgainst(b.second) }
                ?: throw IllegalArgumentException("No adapter for Minecraft $versionName: $ranges")
            check(applicable.count { it.second.priorityAgainst(best.second) == 0 } == 1) {
                "Ambiguous adapters for Minecraft $versionName: $applicable"
            }
            return best.first
        }
    }
}

interface MinecraftVersionNameProvider {
    companion object : MinecraftVersionNameProvider by ServiceLoaderUtil.findService()

    fun currentVersionName(): String
}