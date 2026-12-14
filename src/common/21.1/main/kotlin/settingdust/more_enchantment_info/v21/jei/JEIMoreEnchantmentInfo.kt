package settingdust.more_enchantment_info.v21.jei

import mezz.jei.api.IModPlugin
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.registration.IModIngredientRegistration
import mezz.jei.api.registration.IRecipeCategoryRegistration
import mezz.jei.api.registration.IRecipeRegistration
import mezz.jei.api.runtime.IJeiRuntime
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v21.util.toNativeIdentifier
import settingdust.more_enchantment_info.enchantment.EnchantmentCatalog
import settingdust.more_enchantment_info.viewer.RecipeViewers
import settingdust.more_enchantment_info.util.EnchantmentAdapter

class JEIMoreEnchantmentInfo : IModPlugin {
    init {
        MinecraftVersion.V1211.requireCurrent()
    }

    override fun getPluginUid() = MoreEnchantmentInfo.id("enchantment").toNativeIdentifier()

    override fun onRuntimeAvailable(jeiRuntime: IJeiRuntime) {
        RecipeViewers.register("jei") { enchantment ->
            val focus = jeiRuntime.jeiHelpers.focusFactory.createFocus(
                RecipeIngredientRole.INPUT,
                EnchantmentIngredientHelper.ENCHANTMENT_INGREDIENT,
                enchantment
            )
            jeiRuntime.recipesGui.show(focus)
            true
        }
    }

    override fun onRuntimeUnavailable() = RecipeViewers.unregister("jei")

    override fun registerCategories(registration: IRecipeCategoryRegistration) {
        registration.addRecipeCategories(EnchantmentRecipeCategory(registration.jeiHelpers.guiHelper))
    }

    override fun registerRecipes(registration: IRecipeRegistration) {
        registration.addRecipes(EnchantmentRecipeCategory.TYPE, EnchantmentCatalog.pages("jei"))
    }

    override fun registerIngredients(registration: IModIngredientRegistration) {
        val registry = EnchantmentAdapter.registry ?: return
        registration.register(
            EnchantmentIngredientHelper.ENCHANTMENT_INGREDIENT,
            EnchantmentCatalog.pages().map { it.enchantment },
            EnchantmentIngredientHelper,
            EnchantmentIngredientRenderer,
            registry.holderByNameCodec()
        )
    }
}
