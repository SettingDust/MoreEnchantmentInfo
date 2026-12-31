package settingdust.more_enchantment_info.v26.v264

import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.resources.Identifier
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v26.AtlasFactory

class AtlasFactory264 : AtlasFactory {
    override val version = MinecraftVersion.V26_4

    override fun create(manager: TextureManager, id: Identifier) =
        TextureAtlas(manager, id)
}
