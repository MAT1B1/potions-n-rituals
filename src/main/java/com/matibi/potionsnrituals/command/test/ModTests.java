package com.matibi.potionsnrituals.command.test;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.command.test.tests.AgingTests;
import com.matibi.potionsnrituals.command.test.tests.BanTests;
import com.matibi.potionsnrituals.command.test.tests.BookTests;
import com.matibi.potionsnrituals.command.test.tests.ConfigTests;
import com.matibi.potionsnrituals.command.test.tests.ChronosTests;
import com.matibi.potionsnrituals.command.test.tests.CoreTests;
import com.matibi.potionsnrituals.command.test.tests.EffectTests;
import com.matibi.potionsnrituals.command.test.tests.ItemTests;
import com.matibi.potionsnrituals.command.test.tests.MiasmaTests;
import com.matibi.potionsnrituals.command.test.tests.ParticleTests;
import com.matibi.potionsnrituals.command.test.tests.RegressionTests;
import com.matibi.potionsnrituals.command.test.tests.BlockStoneTests;
import com.matibi.potionsnrituals.command.test.tests.StoneTests;
import com.matibi.potionsnrituals.command.test.tests.SyncTests;
import com.matibi.potionsnrituals.command.test.tests.RitualTests;

public final class ModTests {

    private ModTests() {}

    public static void registerAll() {
        PotionsNRituals.LOGGER.info("Registering tests...");

        Class<?>[] testClasses = {
            AgingTests.class,
            BanTests.class,
            BookTests.class,
            ConfigTests.class,
            ParticleTests.class,
            ChronosTests.class,
            CoreTests.class,
            EffectTests.class,
            ItemTests.class,
            MiasmaTests.class,
            RegressionTests.class,
            StoneTests.class,
            BlockStoneTests.class,
            SyncTests.class,
            RitualTests.class
        };

        for (Class<?> clazz : testClasses) {
            try {
                Class.forName(clazz.getName());
                PotionsNRituals.LOGGER.debug("Loaded test class: {}", clazz.getSimpleName());
            } catch (ClassNotFoundException e) {
                PotionsNRituals.LOGGER.warn("Test class not found: {}", clazz.getName());
            }
        }

        PotionsNRituals.LOGGER.info("Registered {} test(s)", TestRegistry.getAll().size());
    }
}