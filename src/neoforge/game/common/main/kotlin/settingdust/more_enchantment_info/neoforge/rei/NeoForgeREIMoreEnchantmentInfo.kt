package settingdust.more_enchantment_info.neoforge.rei

import me.shedaniel.rei.api.client.plugins.REIClientPlugin
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry
import me.shedaniel.rei.forge.REIPluginClient
import settingdust.more_enchantment_info.util.MinecraftVersion

// REI scans every annotated class in the merged jar, including on Java 21.
@REIPluginClient
class NeoForgeREIMoreEnchantmentInfo : REIClientPlugin {
    private val delegate: REIClientPlugin by lazy {
        val version = when (MinecraftVersion.current) {
            MinecraftVersion.V1211 -> "v21"
            MinecraftVersion.V26_1, MinecraftVersion.V26_2, MinecraftVersion.V26_4 -> "v26"
            else -> error("Unsupported NeoForge version: ${MinecraftVersion.current}")
        }
        Class.forName("settingdust.more_enchantment_info.$version.rei.REIMoreEnchantmentInfo")
            .asSubclass(REIClientPlugin::class.java).getDeclaredConstructor().newInstance()
    }

    override fun registerCategories(registry: CategoryRegistry) = delegate.registerCategories(registry)
    override fun registerDisplays(registry: DisplayRegistry) = delegate.registerDisplays(registry)
}
