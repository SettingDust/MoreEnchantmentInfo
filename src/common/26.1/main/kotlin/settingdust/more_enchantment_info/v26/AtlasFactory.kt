package settingdust.more_enchantment_info.v26

import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.resources.Identifier
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.util.ServiceLoaderUtil

interface AtlasFactory {
    companion object : AtlasFactory by ServiceLoaderUtil.load<AtlasFactory>().single({ it.version.isCurrent() })

    val version: MinecraftVersion

    fun create(manager: TextureManager, id: Identifier): TextureAtlas
}
