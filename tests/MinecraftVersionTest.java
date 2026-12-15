import settingdust.more_enchantment_info.util.MinecraftVersion;

import settingdust.more_enchantment_info.util.MinecraftVersion.Range;
import java.util.List;

public final class MinecraftVersionTest {
    record Provider(String name, Range range) {}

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
        var family = MinecraftVersion.Companion.getV26();
        check(MinecraftVersion.Companion.of("26.1") == MinecraftVersion.V26_1, "26.1");
        check(MinecraftVersion.Companion.of("26.1.2") == MinecraftVersion.V26_1, "26.1.2");
        check(MinecraftVersion.Companion.of("26.2") == MinecraftVersion.V26_2, "26.2");
        check(MinecraftVersion.Companion.of("26.3") == MinecraftVersion.V26_2, "26.3");
        check(MinecraftVersion.Companion.of("26.3.9") == MinecraftVersion.V26_2, "26.3.9");
        check(MinecraftVersion.Companion.of("26.4") == MinecraftVersion.V26_4, "26.4");
        check(MinecraftVersion.Companion.of("26.4.1") == MinecraftVersion.V26_4, "26.4.1");
        for (String version : List.of("26.1.2", "26.2", "26.3", "26.4.1")) {
            check(family.matches(version), version);
            check(java.util.Arrays.stream(MinecraftVersion.values()).filter(v -> v.matches(version)).count() == 1, version);
        }
        for (String bad : List.of("1.20.10", "1.22", "26.0", "26.5", "26.10", "27", "26.2-rc1", "26..2")) {
            check(!family.matches(bad), bad);
            rejects(IllegalArgumentException.class, () -> MinecraftVersion.Companion.of(bad));
        }
        rejects(IllegalArgumentException.class, () -> Range.Companion.between("26.2", "26.2"));
        var old = new Provider("old", Range.Companion.between("26.1", "27"));
        var gui = new Provider("gui", Range.Companion.between("26.2", "27"));
        var fix = new Provider("fix", Range.Companion.exact("26.2"));
        var later = new Provider("later", Range.Companion.between("26.10", "27"));
        for (var list : List.of(List.of(old, gui, fix, later), List.of(later, fix, gui, old))) {
            check(MinecraftVersion.Companion.select("26.1.2", list, Provider::range) == old, "lower bound");
            check(MinecraftVersion.Companion.select("26.2", list, Provider::range) == fix, "exact override");
            check(MinecraftVersion.Companion.select("26.2.0", list, Provider::range) == fix, "trailing zero");
            check(MinecraftVersion.Companion.select("26.2.1", list, Provider::range) == gui, "patch fallback");
            check(MinecraftVersion.Companion.select("26.9", list, Provider::range) == gui, "numeric order");
            check(MinecraftVersion.Companion.select("26.10", list, Provider::range) == later, "new baseline");
            rejects(IllegalArgumentException.class, () -> MinecraftVersion.Companion.select("27", list, Provider::range));
        }
        var duplicate = new Provider("duplicate", Range.Companion.since("26.1"));
        var overlap = List.of(old, duplicate, gui);
        rejects(IllegalStateException.class, () -> MinecraftVersion.Companion.select("26.1", overlap, Provider::range));
        check(MinecraftVersion.Companion.select("26.3", overlap, Provider::range) == gui, "ignore lower tie");
        System.out.println("PASS MinecraftVersion");
    }
}