package settingdust.more_enchantment_info.v21.emi

import dev.emi.emi.api.EmiApi
import dev.emi.emi.api.EmiEntrypoint
import dev.emi.emi.api.EmiPlugin
import dev.emi.emi.api.EmiRegistry
import dev.emi.emi.api.recipe.EmiRecipe
import dev.emi.emi.api.recipe.EmiRecipeCategory
import dev.emi.emi.api.stack.EmiIngredient
import dev.emi.emi.api.stack.EmiStack
import dev.emi.emi.api.widget.SlotWidget
import dev.emi.emi.api.widget.WidgetHolder
import net.minecraft.Util
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Items
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.enchantment.EnchantmentCatalog
import settingdust.more_enchantment_info.enchantment.EnchantmentPage
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v21.MoreEnchantmentInfoSpriteUploader
import settingdust.more_enchantment_info.v21.util.toNativeIdentifier
import settingdust.more_enchantment_info.viewer.RecipeViewers

@EmiEntrypoint
class EmiMoreEnchantmentInfo : EmiPlugin {
    override fun register(registry: EmiRegistry) {
        if (MinecraftVersion.V1211.isCurrent()) EnchantmentCategory.register(registry)
    }
}

private object EnchantmentCategory : EmiRecipeCategory(
    MoreEnchantmentInfo.id("enchantment").toNativeIdentifier(),
    EmiStack.of(Items.ENCHANTED_BOOK),
) {
    override fun getName(): Component = Items.ENCHANTED_BOOK.defaultInstance.hoverName

    fun register(registry: EmiRegistry) {
        registry.addCategory(this)
        for (page in EnchantmentCatalog.pages("emi")) registry.addRecipe(EnchantmentRecipe(page))

        // Resolve against the current EMI reload rather than retaining pages from a previous world.
        RecipeViewers.register("emi") open@{ enchantment ->
            val page = EnchantmentCatalog.page(enchantment) ?: return@open false
            val recipe = EmiApi.getRecipeManager().getRecipe(page.recipeId()) ?: return@open false
            EmiApi.displayRecipe(recipe)
            true
        }
    }
}

private fun EnchantmentPage.recipeId() =
    MoreEnchantmentInfo.id("/enchantment/${id.namespace}/${id.path}").toNativeIdentifier()

private class EnchantmentRecipe(private val page: EnchantmentPage) : EmiRecipe {
    private val books = EmiIngredient.of(page.books.map { EmiStack.of(it) })
    private val applicable = page.applicableItems.map { EmiStack.of(it) }

    override fun getCategory(): EmiRecipeCategory = EnchantmentCategory
    override fun getId() = page.recipeId()
    override fun getInputs() = listOf(books)
    override fun getOutputs() = applicable
    override fun supportsRecipeTree() = false
    override fun hideCraftable() = true
    override fun getDisplayWidth() = page.layout.width
    override fun getDisplayHeight() = page.layout.height

    override fun addWidgets(widgets: WidgetHolder) {
        val layout = page.layout
        val x = layout.slotX - 1
        widgets.addSlot(books, x, layout.bookY - 1)
        widgets.addSlot(EmiIngredient.of(applicable), x, layout.applicableY - 1)
            .appendTooltip(Component.translatable("gui.more_enchantment_info.applicable"))
        if (page.conflicts.isNotEmpty()) {
            widgets.add(ConflictSlot(page, x, layout.conflictY - 1))
        }

        fun text(component: Component, y: Int, maxLines: Int, color: Int) {
            val font = Minecraft.getInstance().font
            val lines = font.split(component, layout.textWidth)
            lines.take(maxLines).forEachIndexed { i, line ->
                widgets.addText(line, layout.textX, y + i * font.lineHeight, color, false)
            }
            if (lines.size > maxLines) {
                widgets.addTooltipText(listOf(component), layout.textX, y, layout.textWidth, maxLines * font.lineHeight)
            }
        }

        text(page.title, layout.titleY, 1, 0x000000)
        page.description?.let {
            val height = (layout.height - layout.descriptionY).coerceAtLeast(0)
            text(it, layout.descriptionY, height / Minecraft.getInstance().font.lineHeight, 0x555555)
        }
        for (property in layout.properties) {
            widgets.addDrawable(property.x, property.y, 10, 10) { graphics, _, _, _ ->
                MoreEnchantmentInfoSpriteUploader.getSprite(property.icon)?.let { sprite ->
                    graphics.blit(1, 1, 0, 8, 8, sprite)
                }
            }
            widgets.addTooltipText(listOf(property.tooltip), property.x, property.y, 10, 10)
        }
    }
}

// Conflicts are display-only. Keep the click target tied to the last rendered book.
private class ConflictSlot(private val page: EnchantmentPage, x: Int, y: Int) : SlotWidget(EmiStack.EMPTY, x, y) {
    private val books = page.conflictBooks.map { EmiStack.of(it) }
    private var index = 0

    init {
        appendTooltip(Component.translatable("gui.more_enchantment_info.exclusion"))
    }

    override fun getStack(): EmiIngredient = books[index]

    override fun drawStack(draw: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        index = (Util.getMillis() / 1000 % books.size).toInt()
        super.drawStack(draw, mouseX, mouseY, delta)
    }

    override fun mouseClicked(mouseX: Int, mouseY: Int, button: Int): Boolean {
        if (button == 0 && RecipeViewers.open(page.conflicts[index], "emi")) return true
        return super.mouseClicked(mouseX, mouseY, button)
    }
}
