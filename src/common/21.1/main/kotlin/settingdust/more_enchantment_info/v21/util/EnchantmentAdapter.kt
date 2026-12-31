package settingdust.more_enchantment_info.v21.util

import net.minecraft.core.Holder
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.EnchantedBookItem
import net.minecraft.network.chat.Component
import net.minecraft.tags.EnchantmentTags
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentInstance
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites
import settingdust.more_enchantment_info.util.EnchantmentAdapter
import settingdust.more_enchantment_info.util.Identifier
import settingdust.more_enchantment_info.util.MinecraftVersion

class EnchantmentAdapter : EnchantmentAdapter {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    override fun Enchantment.descriptionPrefix(id: Identifier): String = "enchantment.${id.namespace}.${id.path}"
    override val Enchantment.name: Component
        get() = description()

    override fun Holder<Enchantment>.isCompatibleWith(other: Holder<Enchantment>) = Enchantment.areCompatible(this, other)

    override val Holder<Enchantment>.isLootable: Boolean
        get() = `is`(EnchantmentTags.ON_RANDOM_LOOT)
    override val Holder<Enchantment>.isTreasure: Boolean
        get() = `is`(EnchantmentTags.TREASURE)
    override val Holder<Enchantment>.isInTable: Boolean
        get() = `is`(EnchantmentTags.IN_ENCHANTING_TABLE)
    override val Holder<Enchantment>.isCurse: Boolean
        get() = `is`(EnchantmentTags.CURSE)
    override val Holder<Enchantment>.isTradeable: Boolean
        get() = `is`(EnchantmentTags.TRADEABLE)
    override val Enchantment.weight: Int
        get() = weight
    override val Enchantment.categoryIcon: Identifier?
        get() = definition().supportedItems().unwrapKey().orElse(null)?.let {
            MoreEnchantmentInfoSprites.categoryForTag(it.location().toCommonIdentifier())
        }

    override fun enchantments(): List<Holder<Enchantment>> =
        settingdust.more_enchantment_info.util.EnchantmentAdapter.registry?.holders()?.toList().orEmpty()

    override fun createBook(enchantment: Holder<Enchantment>, level: Int): ItemStack =
        EnchantedBookItem.createForEnchantment(EnchantmentInstance(enchantment, level))

    override fun applicableItems(enchantment: Enchantment): List<ItemStack> =
        enchantment.definition().supportedItems().map { it.value().defaultInstance }
}
