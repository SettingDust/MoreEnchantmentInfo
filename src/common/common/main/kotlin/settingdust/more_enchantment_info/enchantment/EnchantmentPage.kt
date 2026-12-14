package settingdust.more_enchantment_info.enchantment

import net.minecraft.ChatFormatting
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.world.item.enchantment.Enchantment
import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites as Sprites
import settingdust.more_enchantment_info.util.EnchantmentAdapter
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.description
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.isCompatibleWith
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.isCurse
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.isInTable
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.isLootable
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.isTradeable
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.isTreasure
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.name
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.raritySprite
import settingdust.more_enchantment_info.util.EnchantmentAdapter.Companion.supportedCategories
import settingdust.more_enchantment_info.util.Identifier
import settingdust.more_enchantment_info.viewer.layout.EnchantmentLayout

class EnchantmentPage internal constructor(
    val enchantment: Holder<Enchantment>,
    val id: Identifier,
    private val entries: List<Holder<Enchantment>>,
) {
    private val value = enchantment.value()
    val title: Component
        get() = value.name.copy().append(" ").append(
            Component.literal("${value.minLevel}~${value.maxLevel}").withStyle(ChatFormatting.BLUE)
        )

    // Description providers may change when a language or resource pack is reloaded.
    val description: Component? get() = value.description(value.maxLevel)

    val books by lazy {
        (value.minLevel..value.maxLevel).map { EnchantmentAdapter.createBook(enchantment, it) }
    }
    val applicableItems by lazy { EnchantmentAdapter.applicableItems(value) }
    val conflicts by lazy { entries.filter { it != enchantment && !it.isCompatibleWith(enchantment) } }
    val conflictBooks by lazy { conflicts.map { EnchantmentAdapter.createBook(it, it.value().maxLevel) } }

    val layout by lazy {
        EnchantmentLayout(buildList {
            fun property(icon: Identifier, name: String, detail: String? = null) {
                val key = "gui.more_enchantment_info.$name"
                val tooltip = if (detail == null) Component.translatable(key)
                    else Component.translatable(key, Component.translatable("$key.$detail"))
                add(icon to tooltip)
            }

            for (icon in value.supportedCategories) {
                property(icon, "category", icon.path.removePrefix("category_"))
            }
            val rarity = value.raritySprite
            property(rarity, "rarity", rarity.path.removePrefix("rarity_"))
            if (value.isLootable) property(Sprites.DISCOVERABLE, "discoverable")
            if (value.isInTable) property(Sprites.ENCHANTABLE, "enchantable")
            if (value.isTradeable) property(Sprites.TRADEABLE, "tradeable")
            if (value.isTreasure) property(Sprites.TREASURE, "treasure")
            if (value.isCurse) property(Sprites.CURSE, "curse")
        })
    }
}
