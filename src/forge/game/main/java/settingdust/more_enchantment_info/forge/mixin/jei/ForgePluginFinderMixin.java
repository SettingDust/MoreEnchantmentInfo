package settingdust.more_enchantment_info.forge.mixin.jei;

import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import settingdust.more_enchantment_info.util.MinecraftVersion;

import java.util.List;
import java.util.Set;

@Pseudo
@Mixin(targets = "mezz.jei.forge.startup.ForgePluginFinder", remap = false)
public class ForgePluginFinderMixin {
    @Inject(
            method = "getInstances(Ljava/lang/Class;Ljava/lang/Class;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private static void moreEnchantmentInfo$addPlugin(
            Class<?> annotationClass,
            Class<?> instanceClass,
            CallbackInfoReturnable<List<?>> cir,
            @Local(name = "pluginClassNames") Set<String> pluginClassNames) {
        if (MinecraftVersion.Companion.getCurrent() == MinecraftVersion.V1201) {
            pluginClassNames.add("settingdust.more_enchantment_info.v20.jei.JEIMoreEnchantmentInfo");
        }
    }
}
