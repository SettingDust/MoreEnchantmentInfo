package settingdust.more_enchantment_info.v26.v262

import net.minecraft.client.Minecraft
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v26.ScreenProvider

class ScreenProvider262 : ScreenProvider {
    override val range = MinecraftVersion.Range.between("26.2", "26.5")

    override fun currentScreen(client: Minecraft) = client.gui.screen()
}
