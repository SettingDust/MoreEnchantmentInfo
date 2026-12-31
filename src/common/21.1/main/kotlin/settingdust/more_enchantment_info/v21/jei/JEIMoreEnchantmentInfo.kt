package settingdust.more_enchantment_info.v21.jei

import mezz.jei.api.IModPlugin
import mezz.jei.api.registration.IModIngredientRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v21.util.toNativeIdentifier
import settingdust.more_enchantment_info.enchantment.EnchantmentCatalog
import settingdust.more_enchantment_info.util.EnchantmentAdapter

class JEIMoreEnchantmentInfo : IModPlugin {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    override fun getPluginUid() = MoreEnchantmentInfo.id("enchantment").toNativeIdentifier()

    override fun registerCategories(registration: IRecipeCategoryRegistration) {
        registration.addRecipeCategories(EnchantmentRecipeCategory(registration.jeiHelpers.guiHelper))
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        registration.addRecipes(EnchantmentRecipeCategory.TYPE, EnchantmentCatalog.pages())
    }

    override fun registerIngredients(registration: IModIngredientRegistration) {
        val registry = EnchantmentAdapter.registry ?: return
        registration.register(
            EnchantmentIngredientHelper.ENCHANTMENT_INGREDIENT,
            EnchantmentAdapter.enchantments(),
            EnchantmentIngredientHelper,
            EnchantmentIngredientRenderer,
            registry.holderByNameCodec()
        )
    }
}
