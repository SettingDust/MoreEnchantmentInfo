package settingdust.more_enchantment_info

import settingdust.more_enchantment_info.util.Identifier

object MoreEnchantmentInfo {
    const val ID = "more_enchantment_info"

    val TEXTURE_ATLAS_LOCATION = id("textures/atlas/gui.png")
    val SPRITE_TEXTURE_LOCATION = id("gui")

    fun id(path: String) = Identifier(ID, path)
}
