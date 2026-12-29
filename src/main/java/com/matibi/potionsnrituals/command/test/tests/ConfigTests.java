package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestHelper;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ConfigCatalog;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.config.SerialEntry;
import com.matibi.potionsnrituals.config.Setting;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.PotionsNRituals;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** L'écran de configuration ne doit oublier ni réglage, ni effet. */
public final class ConfigTests {

    static {
        TestRegistry.register("config_every_setting_has_a_page", ConfigTests::testSettings);
        TestRegistry.register("config_every_effect_has_a_page", ConfigTests::testEffects);
        TestRegistry.register("config_effect_lists_keep_their_names", ConfigTests::testEffectLists);
        TestRegistry.register("config_values_survive_the_screen", ConfigTests::testValues);
        TestRegistry.register("config_file_is_read_back", ConfigTests::testFile);
        TestRegistry.register("config_attributes_follow_the_config", ConfigTests::testAttributes);
    }

    private static TestResult testSettings(TestContext ctx) {
        Set<String> shown = new HashSet<>();
        ConfigCatalog.homes().keySet().forEach(setting -> shown.add(setting.potion() == null ? setting.name() : "potion_durations"));
        for (Field field : ModConfig.class.getFields())
            if (field.isAnnotationPresent(SerialEntry.class) && !field.getName().equals("config_version"))
                ctx.helper().assertTrue(shown.contains(field.getName()), field.getName() + " has a page");
        return TestResult.pass();
    }

    /** Les effets d'origine s'écrivent dans le fichier par leur nom court, et un ancien nom complet vaut le même réglage. */
    private static TestResult testEffectLists(TestContext ctx) {
        TestHelper h = ctx.helper();
        ModConfig normal = ModConfig.defaults();
        h.assertEquals(List.of("double_health"), normal.breakable_blocked_effects, "breakable");
        h.assertEquals(List.of("resurrection"), normal.masking_exceptions, "masking");
        h.assertEquals(List.of("ageless", "pregnant"), normal.counter_effect_exceptions, "counter effect");
        h.assertEquals(List.of("alchemist=8", "zeus=8", "reactivation=8"), normal.gauntlet_effect_wear, "wear, always in this order");
        h.assertEquals(List.of("death=8", "resurrection=1"), normal.arrows_per_level, "arrows");
        h.assertEquals(List.of("resurrection=1"), normal.stones_per_level, "stones");

        ModConfig old = ModConfig.parse("""
                {"breakable_blocked_effects": ["potions-n-rituals:double_health"], "death_arrows_per_level": 3, "xp_boost_stone_multiplier": 5}""");
        h.assertEquals("death=3", old.arrows_per_level.getFirst(), "the old number for Death is kept");
        old.upgrade();
        h.assertEquals(normal.xp_boost_stone_multiplier, old.xp_boost_stone_multiplier, "the old default follows the new one");
        Setting blocked = ConfigCatalog.homes().keySet().stream()
                .filter(setting -> setting.name().equals("breakable_blocked_effects")).findFirst().orElseThrow();
        h.assertEquals(blocked.defaultValue(), blocked.get(old), "an old file does not look changed");
        return TestResult.pass();
    }

    private static TestResult testEffects(TestContext ctx) {
        Set<Object> shown = new HashSet<>();
        for (ConfigCatalog.Chapter chapter : ConfigCatalog.CHAPTERS)
            if (chapter.id().equals("effects")) chapter.pages().forEach(page -> shown.add(page.icon().effect().value()));
        BuiltInRegistries.MOB_EFFECT.entrySet().forEach(entry -> {
            if (entry.getKey().identifier().getNamespace().equals(PotionsNRituals.MOD_ID))
                ctx.helper().assertTrue(shown.contains(entry.getValue()), entry.getKey().identifier() + " has a page");
        });
        return TestResult.pass();
    }

    /** Chaque valeur d'origine est dans les limites, et relire ce qu'on écrit ne change rien. */
    private static TestResult testValues(TestContext ctx) {
        var h = ctx.helper();
        ModConfig config = new ModConfig();
        String before = config.toJson();
        for (Setting setting : ConfigCatalog.homes().keySet()) {
            Object value = setting.defaultValue();
            if (setting.unit().isNumber() && setting.potion() == null) {
                double number = (Double) value;
                h.assertTrue(number >= setting.min() && number <= setting.max(), setting.name() + " starts within its limits");
                h.assertEquals(number, setting.limit(number), setting.name() + " can be typed");
                h.assertEquals(setting.min(), setting.at(0), setting.name() + " slider starts at its minimum");
                h.assertTrue(setting.at(1) > setting.at(0), setting.name() + " slider moves");
            }
            setting.set(config, value);
            h.assertEquals(value, setting.get(config), setting.name() + " is kept");
        }
        h.assertEquals(before, config.toJson(), "same file");
        return TestResult.pass();
    }

    /** Le fichier garde tout, et une option abîmée ne fait pas perdre les autres. */
    private static TestResult testFile(TestContext ctx) {
        var h = ctx.helper();
        ModConfig config = new ModConfig();
        config.nether_open = true;
        config.vampirism_heal = 0.375f;
        config.ore_blocks = List.of("minecraft:spawner=#12AB34");
        h.assertEquals(config.toFile(), ModConfig.parse(config.toFile()).toFile(), "same file once read back");
        h.assertTrue(config.toFile().contains("minecraft:spawner=#12AB34"), "blocks stay readable in the file");

        ModConfig damaged = ModConfig.parse("""
                {
                    "syringe_durability": "abc", "max_potion_stack": null, "breakable_blocked_effects": 3,
                    "not_an_option": {"a": [1]}, "vampirism_heal": 0.375
                }""");
        ModConfig normal = ModConfig.defaults();
        h.assertEquals(normal.syringe_durability, damaged.syringe_durability, "a word instead of a number");
        h.assertEquals(normal.max_potion_stack, damaged.max_potion_stack, "an empty value");
        h.assertEquals(normal.breakable_blocked_effects, damaged.breakable_blocked_effects, "a number instead of a list");
        h.assertEquals(0.375f, damaged.vampirism_heal, "the next options are still read");
        return TestResult.pass();
    }

    private static TestResult testAttributes(TestContext ctx) {
        var h = ctx.helper();
        ModConfig config = ModConfig.get();
        double size = config.dwarf_size_loss;
        try {
            double normal = ctx.player().getAttributeValue(Attributes.SCALE);
            config.dwarf_size_loss = 0.25;
            h.giveEffect(ModEffects.DWARF, 200, 0);
            h.assertTrue(Math.abs(ctx.player().getAttributeValue(Attributes.SCALE) - normal * 0.75) < 1.0E-6, "the size follows the config");
            ctx.player().removeEffect(ModEffects.DWARF);
            h.assertTrue(Math.abs(ctx.player().getAttributeValue(Attributes.SCALE) - normal) < 1.0E-6, "the size is back");
        } finally {
            config.dwarf_size_loss = size;
            ctx.player().removeEffect(ModEffects.DWARF);
        }
        return TestResult.pass();
    }
}
