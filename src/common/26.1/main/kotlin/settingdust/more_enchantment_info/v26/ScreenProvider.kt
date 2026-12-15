package settingdust.more_enchantment_info.v26

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.util.ServiceLoaderUtil

interface ScreenProvider {
    companion object : ScreenProvider by MinecraftVersion.select(
        MinecraftVersion.currentVersionName,
        ServiceLoaderUtil.load<ScreenProvider>(),
        ScreenProvider::range,
    )

    val range: MinecraftVersion.Range

    fun currentScreen(client: Minecraft): Screen?
}
