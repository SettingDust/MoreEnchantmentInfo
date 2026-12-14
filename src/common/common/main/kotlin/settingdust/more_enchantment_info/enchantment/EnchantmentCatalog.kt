package settingdust.more_enchantment_info.enchantment

import net.minecraft.client.Minecraft
import net.minecraft.core.Holder
import net.minecraft.world.item.enchantment.Enchantment
import settingdust.more_enchantment_info.util.EnchantmentAdapter
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.key
import java.lang.ref.WeakReference

object EnchantmentCatalog {
    // A viewer registering again has begun a new reload, even if the registry stayed the same.
    private class Snapshot(level: Any, registry: Any, val pages: List<EnchantmentPage>) {
        val level = WeakReference(level)
        val registry = WeakReference(registry)
        val viewers = mutableSetOf<String>()
    }

    private var current: Snapshot? = null

    @Synchronized
    fun pages(registering: String? = null): List<EnchantmentPage> {
        val level = Minecraft.getInstance().level ?: return emptyList()
        val registry = EnchantmentAdapter.registry ?: return emptyList()
        current?.let {
            if (it.level.get() === level && it.registry.get() === registry &&
                (registering == null || it.viewers.add(registering))
            ) return it.pages
        }
        val entries = EnchantmentAdapter.enchantments()
        val pages = entries.mapNotNull { holder ->
            holder.value().key?.let { EnchantmentPage(holder, it, entries) }
        }
        current = Snapshot(level, registry, pages).also {
            if (registering != null) it.viewers.add(registering)
        }
        return pages
    }

    fun page(enchantment: Holder<Enchantment>): EnchantmentPage? =
        pages().firstOrNull { it.enchantment == enchantment }
}
