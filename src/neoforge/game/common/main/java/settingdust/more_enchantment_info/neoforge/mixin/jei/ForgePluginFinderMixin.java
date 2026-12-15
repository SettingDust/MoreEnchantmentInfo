package settingdust.more_enchantment_info.neoforge.mixin.jei;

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
@Mixin(targets = "mezz.jei.neoforge.startup.ForgePluginFinder", remap = false)
public class ForgePluginFinderMixin {
    @Inject(
            method = "getInstances(Ljava/lang/Class;Ljava/lang/Class;)Ljava/util/List;",
            at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private static void moreEnchantmentInfo$addPlugin(
            Class<?> annotationClass,
            Class<?> instanceClass,
            CallbackInfoReturnable<List<?>> cir,
            @Local(name = "pluginClassNames") Set<String> pluginClassNames) {
        switch (MinecraftVersion.Companion.getCurrent()) {
            case V26_1, V26_2, V26_4 -> pluginClassNames.add("settingdust.more_enchantment_info.v26.jei.JEIMoreEnchantmentInfo");
            case V1211 -> pluginClassNames.add("settingdust.more_enchantment_info.v21.jei.JEIMoreEnchantmentInfo");
        }
    }
}
