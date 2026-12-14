package settingdust.more_enchantment_info.viewer

import net.minecraft.core.Holder
import net.minecraft.world.item.enchantment.Enchantment

object RecipeViewers {
    private val navigators = linkedMapOf<String, (Holder<Enchantment>) -> Boolean>()

    @Synchronized
    fun register(id: String, open: (Holder<Enchantment>) -> Boolean) {
        navigators[id] = open
    }

    @Synchronized
    fun unregister(id: String) {
        navigators.remove(id)
    }

    fun open(enchantment: Holder<Enchantment>, preferred: String? = null): Boolean {
        val candidates = synchronized(this) { navigators.toMap() }
        if (preferred != null && candidates[preferred]?.invoke(enchantment) == true) return true
        return candidates.any { (id, open) -> id != preferred && open(enchantment) }
    }
}
