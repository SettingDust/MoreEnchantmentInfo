package settingdust.more_enchantment_info.neoforge.v26

import dev.nyon.klf.MOD_BUS
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.v26.MoreEnchantmentInfoAtlasManager
import settingdust.more_enchantment_info.util.Entrypoint
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v26.util.toNativeIdentifier

class MoreEnchantmentInfoNeoForgeEntrypoint : Entrypoint {
    init {
        MinecraftVersion.require26()
    }

    override fun registerReloadListener() {
        MOD_BUS.addListener<AddClientReloadListenersEvent> { event ->
            event.addListener(MoreEnchantmentInfo.id("sprites").toNativeIdentifier(), MoreEnchantmentInfoAtlasManager)
        }
    }
}
