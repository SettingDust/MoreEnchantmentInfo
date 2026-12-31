import settingdust.more_enchantment_info.util.MinecraftVersion;

import settingdust.more_enchantment_info.MoreEnchantmentInfoSprites;
import settingdust.more_enchantment_info.util.Identifier;
import java.util.List;

public final class MinecraftVersionTest {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    static void rejects(Class<? extends RuntimeException> expected, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            if (expected.isInstance(e)) return;
            throw e;
        }
        throw new AssertionError("Expected " + expected);
    }

    public static void main(String[] args) {
        check(MinecraftVersion.Companion.of("1.20.1") == MinecraftVersion.V1201, "exact family");
        check(MinecraftVersion.Companion.of("1.21.10") == MinecraftVersion.V1211, "patch");
        for (String version : List.of("26.1", "26.1.2", "26.2", "26.3.9")) {
            check(MinecraftVersion.Companion.of(version) == MinecraftVersion.V26_1, version);
        }
        for (String version : List.of("26.4", "26.4.1")) {
            check(MinecraftVersion.Companion.of(version) == MinecraftVersion.V26_4, version);
        }
        for (String bad : List.of("1.20.2", "1.22", "26.0", "26.5", "26.10", "27", "26.2-rc1", "26..2")) {
            rejects(IllegalArgumentException.class, () -> MinecraftVersion.Companion.of(bad));
        }

        var icons = MoreEnchantmentInfoSprites.INSTANCE;
        check(icons.categoryForTag(new Identifier("minecraft", "enchantable/head_armor")) == icons.getCATEGORY_ARMOR_HEAD(), "helmet");
        for (String tag : List.of("mace", "fire_aspect", "melee_weapon", "lunge")) {
            check(icons.categoryForTag(new Identifier("minecraft", "enchantable/" + tag)) == icons.getCATEGORY_WEAPON(), tag);
        }
        check(icons.categoryForTag(new Identifier("custom", "enchantable/mace")) == null, "custom namespace");
        check(icons.categoryForTag(new Identifier("minecraft", "unknown")) == null, "unknown tag");
        System.out.println("PASS MinecraftVersion and enchantment categories");
    }
}
