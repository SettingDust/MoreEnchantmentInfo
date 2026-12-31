package settingdust.more_enchantment_info.forge

import net.minecraftforge.client.event.RegisterClientReloadListenersEvent
import net.minecraftforge.fml.common.Mod
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import dev.nyon.klf.MOD_BUS
import settingdust.more_enchantment_info.v20.MoreEnchantmentInfoSpriteUploader

@Mod(MoreEnchantmentInfo.ID)
object MoreEnchantmentInfoForge {
    init {
        MOD_BUS.addListener<RegisterClientReloadListenersEvent> { event ->
            event.registerReloadListener(MoreEnchantmentInfoSpriteUploader)
        }
    }
}
