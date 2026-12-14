package settingdust.more_enchantment_info.v26.jei

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder
import mezz.jei.api.gui.builder.ITooltipBuilder
import mezz.jei.api.gui.ingredient.IRecipeSlotsView
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder
import mezz.jei.api.helpers.IGuiHelper
import mezz.jei.api.recipe.IFocusGroup
import mezz.jei.api.recipe.RecipeIngredientRole
import mezz.jei.api.recipe.category.IRecipeCategory
import mezz.jei.api.recipe.types.IRecipeType
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Items
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.enchantment.EnchantmentPage
import settingdust.more_enchantment_info.viewer.layout.EnchantmentLayout
import settingdust.more_enchantment_info.v26.util.toNativeIdentifier

class EnchantmentRecipeCategory(private val guiHelper: IGuiHelper) : IRecipeCategory<EnchantmentPage> {
    companion object {
        val TYPE = IRecipeType.create(MoreEnchantmentInfo.ID, "enchantment", EnchantmentPage::class.java)
    }

    override fun getRecipeType() = TYPE
    override fun getTitle() = Items.ENCHANTED_BOOK.getName(Items.ENCHANTED_BOOK.defaultInstance)
    override fun getIcon() = guiHelper.createDrawableItemLike(Items.ENCHANTED_BOOK)
    override fun getWidth() = EnchantmentLayout.WIDTH
    override fun getHeight() = EnchantmentLayout.HEIGHT
    override fun getIdentifier(recipe: EnchantmentPage) = recipe.id.toNativeIdentifier()

    override fun setRecipe(builder: IRecipeLayoutBuilder, recipe: EnchantmentPage, focuses: IFocusGroup) {
        val layout = recipe.layout
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
            .add(EnchantmentIngredientHelper.ENCHANTMENT_INGREDIENT, recipe.enchantment)
        builder.addInputSlot(layout.slotX, layout.bookY)
            .setSlotName("ENCHANTMENT")
            .addItemStacks(recipe.books)
            .setStandardSlotBackground()

        if (recipe.applicableItems.isNotEmpty()) {
            builder.addOutputSlot(layout.slotX, layout.applicableY)
                .setSlotName("APPLICABLE")
                .addRichTooltipCallback { _, tooltip -> tooltip.add(Component.translatable("gui.more_enchantment_info.applicable")) }
                .addItemStacks(recipe.applicableItems)
                .setStandardSlotBackground()
        }
        if (recipe.conflicts.isNotEmpty()) {
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, layout.slotX, layout.conflictY)
                .setSlotName("EXCLUSION")
                .addRichTooltipCallback { _, tooltip -> tooltip.add(Component.translatable("gui.more_enchantment_info.exclusion")) }
                .addIngredients(EnchantmentIngredientHelper.ENCHANTMENT_INGREDIENT, recipe.conflicts)
                .setStandardSlotBackground()
        }
    }

    override fun createRecipeExtras(builder: IRecipeExtrasBuilder, recipe: EnchantmentPage, focuses: IFocusGroup) {
        val layout = recipe.layout
        builder.addText(recipe.title, layout.textWidth, 10)
            .setColor(ChatFormatting.WHITE.color!! or (0xFF shl 24))
            .setPosition(layout.textX, layout.titleY)
            .setShadow(true)
        recipe.description?.let {
            builder.addText(it, layout.textWidth, layout.height - layout.descriptionY)
                .setPosition(layout.textX, layout.descriptionY)
                .setLineSpacing(1)
                .setColor(ChatFormatting.DARK_GRAY.color!! or (0xFF shl 24))
        }
        for (property in layout.properties) {
            builder.addDrawable(DrawableSpriteDrawable(property.icon, 8, 8, 1, 1, 1, 1), property.x, property.y)
        }
    }

    override fun getTooltip(
        tooltip: ITooltipBuilder,
        recipe: EnchantmentPage,
        recipeSlotsView: IRecipeSlotsView,
        mouseX: Double,
        mouseY: Double
    ) {
        recipe.layout.properties.firstOrNull { it.contains(mouseX, mouseY) }?.let { tooltip.add(it.tooltip) }
    }
}
