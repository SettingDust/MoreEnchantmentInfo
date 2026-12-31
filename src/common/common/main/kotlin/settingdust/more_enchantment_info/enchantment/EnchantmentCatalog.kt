package settingdust.more_enchantment_info.enchantment

import settingdust.more_enchantment_info.util.EnchantmentAdapter
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.key

object EnchantmentCatalog {
    fun pages(): List<EnchantmentPage> {
        val entries = EnchantmentAdapter.enchantments()
        return entries.mapNotNull { holder ->
            holder.value().key?.let { EnchantmentPage(holder, it, entries) }
        }
    }
}
