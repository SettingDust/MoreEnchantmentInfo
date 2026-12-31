package settingdust.more_enchantment_info.neoforge

import net.neoforged.fml.common.Mod
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.util.Entrypoint
import settingdust.more_enchantment_info.util.ServiceLoaderUtil

@Mod(MoreEnchantmentInfo.ID)
object MoreEnchantmentInfoNeoForge {
    init {
        ServiceLoaderUtil.findService<Entrypoint>().registerReloadListener()
    }
}
