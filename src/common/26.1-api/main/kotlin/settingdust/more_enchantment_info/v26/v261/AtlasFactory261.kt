package settingdust.more_enchantment_info.v26.v261

import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureManager
import net.minecraft.resources.Identifier
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v26.AtlasFactory

class AtlasFactory261 : AtlasFactory {
    override val range = MinecraftVersion.Range.between("26.1", "26.4")

    override fun create(manager: TextureManager, id: Identifier) =
        TextureAtlas(id).also { manager.register(id, it) }
}
