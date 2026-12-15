package settingdust.more_enchantment_info.v26

import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.resources.Identifier
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.util.ServiceLoaderUtil

interface AtlasFactory {
    companion object : AtlasFactory by MinecraftVersion.select(
        MinecraftVersion.currentVersionName,
        ServiceLoaderUtil.load<AtlasFactory>(),
        AtlasFactory::range,
    )

    val range: MinecraftVersion.Range

    fun create(manager: TextureManager, id: Identifier): TextureAtlas
}
