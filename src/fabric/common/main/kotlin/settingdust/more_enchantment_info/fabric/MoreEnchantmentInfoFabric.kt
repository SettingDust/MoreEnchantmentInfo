package settingdust.more_enchantment_info.fabric

import settingdust.more_enchantment_info.util.Entrypoint
import settingdust.more_enchantment_info.util.ServiceLoaderUtil

object MoreEnchantmentInfoFabric {
    fun clientInit() {
        ServiceLoaderUtil.findService<Entrypoint>().registerReloadListener()
    }
}
