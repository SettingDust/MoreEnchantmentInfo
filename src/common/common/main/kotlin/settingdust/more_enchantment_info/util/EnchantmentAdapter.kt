package settingdust.more_enchantment_info.util

import net.minecraft.client.Minecraft
import net.minecraft.locale.Language
import net.minecraft.core.Holder
import net.minecraft.world.item.ItemStack
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentInstance
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites
import settingdust.more_enchantment_info.util.RegistryAdapter.Companion.getHolderOrNull
import settingdust.more_enchantment_info.util.RegistryAdapter.Companion.getIdentifier
import settingdust.more_enchantment_info.util.RegistryAdapter.Companion.getRegistry
import kotlin.jvm.optionals.getOrNull

interface EnchantmentAdapter {
    companion object : EnchantmentAdapter by ServiceLoaderUtil.findService() {
        val DESCRIPTION_KEYS: Array<String> = arrayOf("desc", "description", "info")

        val registry: Registry<Enchantment>?
            get() = Minecraft.getInstance().level?.registryAccess()?.getRegistry(Registries.ENCHANTMENT)

        val Enchantment.key: Identifier?
            get() = registry?.getIdentifier(this)
        val Enchantment.resourceKey: ResourceKey<Enchantment>?
            get() = registry?.getResourceKey(this)?.getOrNull()
        val Enchantment.holder: Holder<Enchantment>?
            get() {
                return registry?.getHolderOrNull(resourceKey ?: return null)
            }

        val Enchantment.raritySprite: Identifier
            get() = when {
                weight >= 10 -> MoreEnchantmentInfoSprites.RARITY_COMMON
                weight >= 5 -> MoreEnchantmentInfoSprites.RARITY_UNCOMMON
                weight >= 2 -> MoreEnchantmentInfoSprites.RARITY_RARE
                else -> MoreEnchantmentInfoSprites.RARITY_VERY_RARE
            }

        fun Enchantment.description(level: Int): Component? {
            val key = findDescriptionKey(level) ?: return null
            return Component.translatable(key)
        }

        fun Enchantment.findDescriptionKey(level: Int): String? {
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

    val Enchantment.descriptionPrefix: String
    val Enchantment.name: Component

    fun Holder<Enchantment>.isCompatibleWith(other: Holder<Enchantment>): Boolean
    val Enchantment.isLootable: Boolean
    val Enchantment.isTreasure: Boolean
    val Enchantment.isInTable: Boolean
    val Enchantment.isCurse: Boolean
    val Enchantment.isTradeable: Boolean
    val Enchantment.weight: Int

    val Enchantment.supportedCategories: List<Identifier>

    fun EnchantmentInstance(enchantment: Holder<Enchantment>, level: Int): EnchantmentInstance

    fun enchantments(): List<Holder<Enchantment>>
    fun createBook(enchantment: Holder<Enchantment>, level: Int): ItemStack
    fun applicableItems(enchantment: Enchantment): List<ItemStack>
}
