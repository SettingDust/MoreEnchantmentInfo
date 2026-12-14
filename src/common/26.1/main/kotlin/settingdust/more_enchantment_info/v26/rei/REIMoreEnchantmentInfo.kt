package settingdust.more_enchantment_info.v26.rei

import me.shedaniel.math.Point
import me.shedaniel.math.Rectangle
import me.shedaniel.rei.api.client.REIRuntime
import me.shedaniel.rei.api.client.gui.widgets.Widget
import me.shedaniel.rei.api.client.gui.widgets.Widgets
import me.shedaniel.rei.api.client.plugins.REIClientPlugin
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry
import me.shedaniel.rei.api.client.registry.display.DisplayCategory
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry
import me.shedaniel.rei.api.client.view.ViewSearchBuilder
import me.shedaniel.rei.api.common.category.CategoryIdentifier
import me.shedaniel.rei.api.common.display.Display
import me.shedaniel.rei.api.common.display.DisplaySerializer
import me.shedaniel.rei.api.common.util.EntryIngredients
import me.shedaniel.rei.api.common.util.EntryStacks
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Items
import settingdust.more_enchantment_info.MoreEnchantmentInfo
import settingdust.more_enchantment_info.enchantment.EnchantmentCatalog
import settingdust.more_enchantment_info.enchantment.EnchantmentPage
import settingdust.more_enchantment_info.v26.util.toNativeIdentifier
import settingdust.more_enchantment_info.viewer.RecipeViewers
import settingdust.more_enchantment_info.viewer.layout.EnchantmentLayout
import java.util.Optional

class REIMoreEnchantmentInfo : REIClientPlugin {
    override fun registerCategories(registry: CategoryRegistry) {
        registry.add(EnchantmentCategory)
    }

    override fun registerDisplays(registry: DisplayRegistry) {
        RecipeViewers.unregister("rei")
        val pages = EnchantmentCatalog.pages("rei")
        if (pages.isEmpty()) return
        for (page in pages) registry.add(EnchantmentDisplay(page))

        RecipeViewers.register("rei") { enchantment ->
            val book = EnchantmentCatalog.page(enchantment)?.books?.firstOrNull() ?: return@register false
            ViewSearchBuilder.builder()
                .filterCategory(EnchantmentCategory.categoryIdentifier)
                .addUsagesFor(EntryStacks.of(book))
                .open()
        }
    }
}

private class EnchantmentDisplay(val page: EnchantmentPage) : Display {
    private val inputs = listOf(EntryIngredients.ofItemStacks(page.books))
    private val outputs = if (page.applicableItems.isEmpty()) emptyList()
        else listOf(EntryIngredients.ofItemStacks(page.applicableItems))

    override fun getCategoryIdentifier() = EnchantmentCategory.categoryIdentifier
    override fun getDisplayLocation() = Optional.of(page.id.toNativeIdentifier())
    override fun getInputEntries() = inputs
    override fun getOutputEntries() = outputs

    // Client-generated information only; never synced from the server.
    override fun getSerializer(): DisplaySerializer<EnchantmentDisplay>? = null
}

private object EnchantmentCategory : DisplayCategory<EnchantmentDisplay> {
    private const val PADDING = 4
    private val id = CategoryIdentifier.of<EnchantmentDisplay>(MoreEnchantmentInfo.ID, "enchantment")

    override fun getCategoryIdentifier() = id
    override fun getTitle() = Items.ENCHANTED_BOOK.getName(Items.ENCHANTED_BOOK.defaultInstance)
    override fun getIcon() = EntryStacks.of(Items.ENCHANTED_BOOK)
    override fun getDisplayHeight() = EnchantmentLayout.HEIGHT + PADDING * 2
    override fun getDisplayWidth(display: EnchantmentDisplay) = display.page.layout.width + PADDING * 2

    override fun setupDisplay(display: EnchantmentDisplay, bounds: Rectangle): List<Widget> = buildList {
        val page = display.page
        val layout = page.layout
        val x = bounds.x + (bounds.width - layout.width) / 2
        val y = bounds.y + PADDING
        add(Widgets.createRecipeBase(bounds))

        fun slot(top: Int) = Widgets.createSlot(Point(x + layout.slotX, y + top))
        add(slot(layout.bookY).entries(display.inputEntries.single()).markInput())
        if (page.applicableItems.isNotEmpty()) {
            val hint = Component.translatable("gui.more_enchantment_info.applicable")
            add(slot(layout.applicableY).entries(page.applicableItems.map { EntryStacks.of(it).tooltip(hint) }).markOutput())
        }
        // An unmarked slot stays interactive without indexing incompatible books as recipes or uses.
        if (page.conflictBooks.isNotEmpty()) {
            val hint = Component.translatable("gui.more_enchantment_info.exclusion")
            add(slot(layout.conflictY).entries(page.conflictBooks.map { EntryStacks.of(it).tooltip(hint) }))
        }

        for (property in layout.properties) {
            val icon = MoreEnchantmentInfo.id("textures/more_enchantment_info/atlas/gui/${property.icon.path}.png")
            val left = x + property.x
            val top = y + property.y
            add(Widgets.createTexturedWidget(icon.toNativeIdentifier(), left + 1, top + 1, 0f, 0f, 8, 8, 8, 8))
            add(Widgets.createTooltip(Rectangle(left, top, 10, 10), property.tooltip))
        }

        val font = Minecraft.getInstance().font
        fun text(component: Component, top: Int, height: Int, shadow: Boolean) {
            val area = Rectangle(x + layout.textX, y + top, layout.textWidth, height)
            val lines = font.split(component, area.width)
            val visible = lines.take((height + 1) / 10)
            add(Widgets.wrapRenderer(area) { graphics, rect, _, _, _ ->
                val color = if (shadow || REIRuntime.getInstance().isDarkThemeEnabled) -1 else 0xFF404040.toInt()
                visible.forEachIndexed { i, line ->
                    graphics.drawString(font, line, rect.x, rect.y + i * 10, color, shadow)
                }
            })
            if (visible.size < lines.size) add(Widgets.createTooltip(area, component))
        }
        text(page.title, layout.titleY, 10, true)
        page.description?.let { text(it, layout.descriptionY, layout.height - layout.descriptionY, false) }
    }
}
