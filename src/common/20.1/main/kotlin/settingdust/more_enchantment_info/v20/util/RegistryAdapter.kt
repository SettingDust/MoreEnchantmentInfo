package settingdust.more_enchantment_info.v20.util

import net.minecraft.core.Registry
import net.minecraft.core.RegistryAccess
import net.minecraft.resources.ResourceKey
import settingdust.more_enchantment_info.util.MinecraftVersion
import settingdust.more_enchantment_info.util.RegistryAdapter

class RegistryAdapter : RegistryAdapter {
    init {
        MinecraftVersion.V1201.requireCurrent()
    }

    override fun <T : Any> RegistryAccess.getRegistry(registryKey: ResourceKey<Registry<T>>): Registry<T> =
        registryOrThrow(registryKey)

    override fun <T : Any> Registry<T>.getIdentifier(value: T) = getKey(value)?.toCommonIdentifier()
}
