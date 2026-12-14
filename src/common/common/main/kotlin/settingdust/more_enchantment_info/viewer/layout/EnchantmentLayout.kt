package settingdust.more_enchantment_info.viewer.layout

import net.minecraft.network.chat.Component
import settingdust.more_enchantment_info.util.Identifier

data class PropertyPlacement(val x: Int, val y: Int, val icon: Identifier, val tooltip: Component) {
    fun contains(mouseX: Double, mouseY: Double) =
        mouseX >= x && mouseX < x + 10 && mouseY >= y && mouseY < y + 10
}

class EnchantmentLayout(icons: List<Pair<Identifier, Component>>, val width: Int = WIDTH) {
    companion object {
        const val WIDTH = 144
        const val HEIGHT = 60
    }

    val height = HEIGHT
    val slotX = 1
    val bookY = 1
    val applicableY = 21
    val conflictY = 41
    val titleY = 0
    val textX = 20
    val textWidth = width - textX
    private val columns = (textWidth / 10).coerceAtLeast(1)
    val properties = icons.mapIndexed { i, (icon, tooltip) ->
        PropertyPlacement(textX + i % columns * 10, 10 + i / columns * 10, icon, tooltip)
    }
    val descriptionY = (properties.lastOrNull()?.y ?: 10) + 11
}
