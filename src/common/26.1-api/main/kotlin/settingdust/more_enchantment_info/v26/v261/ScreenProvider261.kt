package settingdust.more_enchantment_info.v26.v261

import net.minecraft.client.Minecraft
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.v26.ScreenProvider

class ScreenProvider261 : ScreenProvider {
    override val range = MinecraftVersion.Range.between("26.1", "26.2")

    override fun currentScreen(client: Minecraft) = client.screen
}
