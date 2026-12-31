package settingdust.more_enchantment_info.v20.util

import net.minecraft.core.Holder
import net.minecraft.world.item.ItemStack
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.item.EnchantedBookItem
import net.minecraft.network.chat.Component
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.EnchantmentCategory
import net.minecraft.world.item.enchantment.EnchantmentInstance
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_ARMOR
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_ARMOR_CHEST
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_ARMOR_FEET
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_ARMOR_HEAD
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_ARMOR_LEGS
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_BOW
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_BREAKABLE
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_CROSSBOW
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_DIGGER
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_FISHING_ROD
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_TRIDENT
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_VANISHABLE
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_WEAPON
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites.CATEGORY_WEARABLE
import settingdust.more_enchantment_info.util.EnchantmentAdapter
import settingdust.more_enchantment_info.util.Identifier
import settingdust.more_enchantment_info.util.MinecraftVersion

class EnchantmentAdapter : EnchantmentAdapter {
    companion object {
        val CATEGORY_TO_TEXTURE by lazy {
            mapOf(
                EnchantmentCategory.ARMOR to CATEGORY_ARMOR,
                EnchantmentCategory.ARMOR_FEET to CATEGORY_ARMOR_FEET,
                EnchantmentCategory.ARMOR_LEGS to CATEGORY_ARMOR_LEGS,
                EnchantmentCategory.ARMOR_CHEST to CATEGORY_ARMOR_CHEST,
                EnchantmentCategory.ARMOR_HEAD to CATEGORY_ARMOR_HEAD,
                EnchantmentCategory.WEAPON to CATEGORY_WEAPON,
                EnchantmentCategory.DIGGER to CATEGORY_DIGGER,
                EnchantmentCategory.FISHING_ROD to CATEGORY_FISHING_ROD,
                EnchantmentCategory.BREAKABLE to CATEGORY_BREAKABLE,
                EnchantmentCategory.BOW to CATEGORY_BOW,
                EnchantmentCategory.WEARABLE to CATEGORY_WEARABLE,
                EnchantmentCategory.CROSSBOW to CATEGORY_CROSSBOW,
                EnchantmentCategory.TRIDENT to CATEGORY_TRIDENT,
                EnchantmentCategory.VANISHABLE to CATEGORY_VANISHABLE
            )
        }
    }

    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    override fun Enchantment.descriptionPrefix(id: Identifier): String = descriptionId
    override val Enchantment.name: Component
        get() = Component.translatable(descriptionId)

    override fun Holder<Enchantment>.isCompatibleWith(other: Holder<Enchantment>) = value().isCompatibleWith(other.value())

    override val Holder<Enchantment>.isLootable: Boolean
        get() = value().isDiscoverable
    override val Holder<Enchantment>.isTreasure: Boolean
        get() = value().isTreasureOnly
    override val Holder<Enchantment>.isInTable: Boolean
        get() = value().isDiscoverable && !isTreasure
    override val Holder<Enchantment>.isCurse: Boolean
        get() = value().isCurse
    override val Holder<Enchantment>.isTradeable: Boolean
        get() = value().isTradeable
    override val Enchantment.weight: Int
        get() = rarity.weight
    override val Enchantment.categoryIcon: Identifier?
        get() = CATEGORY_TO_TEXTURE[category]

    override fun enchantments(): List<Holder<Enchantment>> =
        settingdust.more_enchantment_info.util.EnchantmentAdapter.registry?.holders()?.toList().orEmpty()

    override fun createBook(enchantment: Holder<Enchantment>, level: Int): ItemStack =
        EnchantedBookItem.createForEnchantment(EnchantmentInstance(enchantment.value(), level))

    override fun applicableItems(enchantment: Enchantment): List<ItemStack> =
        BuiltInRegistries.ITEM.stream().map { it.defaultInstance }.filter { enchantment.canEnchant(it) }.toList()
}
