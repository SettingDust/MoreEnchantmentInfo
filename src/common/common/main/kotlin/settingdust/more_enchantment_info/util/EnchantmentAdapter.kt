package settingdust.more_enchantment_info.util

import net.minecraft.client.Minecraft
import net.minecraft.locale.Language
import net.minecraft.core.Holder
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.world.item.enchantment.Enchantment
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites
import settingdust.more_enchantment_info.util.RegistryAdapter.Companion.getIdentifier
import settingdust.more_enchantment_info.util.RegistryAdapter.Companion.getRegistry

interface EnchantmentAdapter {
    companion object : EnchantmentAdapter by ServiceLoaderUtil.findService() {
        val DESCRIPTION_KEYS: Array<String> = arrayOf("desc", "description", "info")

        val registry: Registry<Enchantment>?
            get() = Minecraft.getInstance().level?.registryAccess()?.getRegistry(Registries.ENCHANTMENT)

        val Enchantment.key: Identifier?
            get() = registry?.getIdentifier(this)

        val Enchantment.raritySprite: Identifier
            get() = when {
                weight >= 10 -> MoreEnchantmentInfoSprites.RARITY_COMMON
                weight >= 5 -> MoreEnchantmentInfoSprites.RARITY_UNCOMMON
                weight >= 2 -> MoreEnchantmentInfoSprites.RARITY_RARE
                else -> MoreEnchantmentInfoSprites.RARITY_VERY_RARE
            }

        fun Enchantment.description(id: Identifier, level: Int): Component? {
            val key = findDescriptionKey(descriptionPrefix(id), level) ?: return null
            return Component.translatable(key)
        }

        private fun findDescriptionKey(descriptionPrefix: String, level: Int): String? {
            for (descriptionKey in DESCRIPTION_KEYS) {
                var key = "${descriptionPrefix}.${descriptionKey}"
                if (Language.getInstance().has(key)) {
                    return key
                }
                key = "$key.$level"
                if (Language.getInstance().has(key)) {
                    return key
                }
            }
            return null
        }
    }

    fun Enchantment.descriptionPrefix(id: Identifier): String
    val Enchantment.name: Component

    fun Holder<Enchantment>.isCompatibleWith(other: Holder<Enchantment>): Boolean
    val Holder<Enchantment>.isLootable: Boolean
    val Holder<Enchantment>.isTreasure: Boolean
    val Holder<Enchantment>.isInTable: Boolean
    val Holder<Enchantment>.isCurse: Boolean
    val Holder<Enchantment>.isTradeable: Boolean
    val Enchantment.weight: Int

    val Enchantment.categoryIcon: Identifier?

    fun enchantments(): List<Holder<Enchantment>>
    fun createBook(enchantment: Holder<Enchantment>, level: Int): ItemStack
    fun applicableItems(enchantment: Enchantment): List<ItemStack>
}
