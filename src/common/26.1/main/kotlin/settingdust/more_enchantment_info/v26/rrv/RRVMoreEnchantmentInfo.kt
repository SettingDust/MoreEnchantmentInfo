package settingdust.more_enchantment_info.v26.rrv

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin
import cc.cassian.rrv.api.client.RecipeScreenContext
import cc.cassian.rrv.api.overlay.ButtonData
import cc.cassian.rrv.api.recipe.ItemView
import cc.cassian.rrv.api.recipe.ReliableClientRecipe
import cc.cassian.rrv.api.recipe.ReliableClientRecipeType
import cc.cassian.rrv.api.recipe.SlotPlacementDefinition
import cc.cassian.rrv.common.recipe.inventory.RecipeViewMenu
import cc.cassian.rrv.common.recipe.inventory.RecipeViewScreen
import cc.cassian.rrv.common.recipe.inventory.SlotContent
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.item.Items
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.enchantment.EnchantmentCatalog
import settingdust.more_enchantment_info.enchantment.EnchantmentPage
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v26.ScreenProvider
import settingdust.more_enchantment_info.v26.MoreEnchantmentInfoAtlasManager
import settingdust.more_enchantment_info.v26.util.toNativeIdentifier
import settingdust.more_enchantment_info.viewer.RecipeViewers
import settingdust.more_enchantment_info.viewer.layout.EnchantmentLayout

// Match RRV’s villager card and keep the share button inside the header.
private const val FRAME_WIDTH = 146
private const val PADDING = 4
private const val SHARE_INSET = 16

class RRVMoreEnchantmentInfo : ReliableRecipeViewerClientPlugin {
    override fun onIntegrationInitialize() {
        // NeoForge shares its mod metadata with older Minecraft versions.
        if (MinecraftVersion.V261.isCurrent()) EnchantmentType.register()
    }
}

private object EnchantmentType : ReliableClientRecipeType {
    private val identifier = Identifier.fromNamespaceAndPath(MoreEnchantmentInfo.ID, "enchantment")
    private val background = Identifier.fromNamespaceAndPath(MoreEnchantmentInfo.ID, "textures/gui/v26/enchantment.png")

    override fun getId() = identifier
    override fun getDisplayName() = Items.ENCHANTED_BOOK.getName(icon)
    override fun getIcon() = Items.ENCHANTED_BOOK.defaultInstance
    override fun getDisplayWidth() = FRAME_WIDTH
    override fun getDisplayHeight() = EnchantmentLayout.HEIGHT + 2 * PADDING
    override fun getGuiTexture() = background

    override fun placeRecipeShareButton(info: RecipeViewMenu.DisplayInfo) =
        ButtonData(info.guiRight() - SHARE_INSET, info.guiTop() + 5, true)

    fun register() {
        ItemView.addClientRecipeProvider { recipes ->
            EnchantmentCatalog.pages("rrv").mapTo(recipes, ::EnchantmentRecipe)
        }
        RecipeViewers.register("rrv") { enchantment ->
            val page = EnchantmentCatalog.page(enchantment) ?: return@register false
            val book = page.books.firstOrNull() ?: return@register false
            ItemView.openForStackIngredient(book, this)
            val screen = ScreenProvider.currentScreen(Minecraft.getInstance()) as? RecipeViewScreen
            screen?.getMenu()?.currentDisplay?.any {
                it is EnchantmentRecipe && it.id == page.id.toNativeIdentifier()
            } == true
        }
    }
}

private class EnchantmentRecipe(private val page: EnchantmentPage) : ReliableClientRecipe {
    private val layout = EnchantmentLayout(
        page.layout.properties.map { it.icon to it.tooltip }, FRAME_WIDTH - 2 * PADDING
    )
    private val books = SlotContent.of(page.books)
    private val applicable = page.applicableItems.takeIf { it.isNotEmpty() }?.let { SlotContent.of(it) }

    override fun getType(): ReliableClientRecipeType = EnchantmentType
    override fun getId() = page.id.toNativeIdentifier()
    override fun isVisualOnly() = true
    override fun getIngredients() = listOf(books)
    override fun getResults() = listOfNotNull(applicable)

    override fun addSlots(builder: SlotPlacementDefinition) {
        builder.addItemSlot(books, PADDING + layout.slotX, PADDING + layout.bookY).addDefaultSlotBackground()
        applicable?.let {
            builder.addItemSlot(it, PADDING + layout.slotX, PADDING + layout.applicableY).addDefaultSlotBackground()
                .addAdditionalStackModifier { _, tooltip ->
                    tooltip.add(Component.translatable("gui.more_enchantment_info.applicable"))
                }
        }
        // Only slots returned by getIngredients/getResults belong in the recipe index.
        if (page.conflictBooks.isNotEmpty()) {
            builder.addItemSlot(SlotContent.of(page.conflictBooks), PADDING + layout.slotX, PADDING + layout.conflictY)
                .addDefaultSlotBackground()
                .addAdditionalStackModifier { _, tooltip ->
                    tooltip.add(Component.translatable("gui.more_enchantment_info.exclusion"))
                }
        }
    }

    override fun renderRecipe(context: RecipeScreenContext) {
        val graphics = context.guiGraphics()
        graphics.pose().pushMatrix()
        graphics.pose().translate(PADDING.toFloat(), PADDING.toFloat())
        renderContent(context, context.mouseX() - PADDING, context.mouseY() - PADDING)
        graphics.pose().popMatrix()
    }

    private fun renderContent(context: RecipeScreenContext, mouseX: Int, mouseY: Int) {
        val graphics = context.guiGraphics()
        val font = context.font()
        val title = page.title
        val titleWidth = layout.textWidth + PADDING - SHARE_INSET - 2
        val titleLines = font.split(title, titleWidth)
        titleLines.firstOrNull()?.let {
            graphics.text(font, it, layout.textX, layout.titleY, -1, true)
        }
        if (titleLines.size > 1 && mouseX in layout.textX until layout.textX + titleWidth &&
            mouseY in layout.titleY until layout.titleY + 10
        ) context.setTooltip(title)

        page.description?.let { description ->
            val lines = font.split(description, layout.textWidth)
            val spacing = font.lineHeight + 1
            val rows = ((layout.height - layout.descriptionY + 1) / spacing).coerceAtLeast(0)
            for (i in 0 until minOf(rows, lines.size)) {
                graphics.text(font, lines[i], layout.textX, layout.descriptionY + i * spacing, 0xFF555555.toInt(), false)
            }
            if (lines.size > rows && mouseX in layout.textX until layout.width &&
                mouseY in layout.descriptionY until layout.height
            ) context.setTooltip(description)
        }

        val atlas = MoreEnchantmentInfoAtlasManager.getAtlas()
        val texture = MoreEnchantmentInfo.TEXTURE_ATLAS_LOCATION.toNativeIdentifier()
        for (property in layout.properties) {
            val sprite = atlas.getSprite(property.icon.toNativeIdentifier())
            val x = property.x + 1
            val y = property.y + 1
            graphics.blit(texture, x, y, x + 8, y + 8, sprite.u0, sprite.u1, sprite.v0, sprite.v1)
            if (property.contains(mouseX.toDouble(), mouseY.toDouble())) {
                context.setTooltip(property.tooltip)
            }
        }
    }
}
