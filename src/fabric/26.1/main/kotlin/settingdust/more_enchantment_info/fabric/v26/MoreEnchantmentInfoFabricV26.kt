package settingdust.more_enchantment_info.fabric.v26

import net.fabricmc.fabric.api.resource.v1.ResourceLoader
import net.minecraft.server.packs.PackType
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.util.Entrypoint
import settingdust.more_enchantment_info.v26.util.toNativeIdentifier
import settingdust.more_enchantment_info.v26.MoreEnchantmentInfoAtlasManager

class MoreEnchantmentInfoFabricV26 : Entrypoint {
    override fun registerReloadListener() {
        ResourceLoader.get(PackType.CLIENT_RESOURCES)
            .registerReloadListener(MoreEnchantmentInfo.id("sprite_uploader").toNativeIdentifier(), MoreEnchantmentInfoAtlasManager)
    }
}
