package com.matibi.potionsnrituals.effect.custom.brainwashing;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DisorientVillagerHandler {
    /** Remises d'origine de chaque offre, pour les restaurer sans toucher aux usages des échanges. */
    private static final Map<UUID, int[]> ORIGINAL_PRICE_DIFFS = new HashMap<>();

    public static void register() {
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, _) -> {
            if (entity instanceof Villager villager)
                ORIGINAL_PRICE_DIFFS.remove(villager.getUUID());
        });

        ServerTickEvents.END_LEVEL_TICK.register(world -> {
            if (world.getGameTime() % 10 != 0) return;

            world.getAllEntities().forEach(entity -> {
                if (!(entity instanceof Villager villager)) return;

                UUID villagerId = villager.getUUID();
                if (villager.hasEffect(ModEffects.BRAINWASHING)) {
                    RandomSource random = villager.getRandom();
                    var offers = villager.getOffers();

                    ORIGINAL_PRICE_DIFFS.computeIfAbsent(villagerId, _ -> {
                        int[] diffs = new int[offers.size()];
                        for (int i = 0; i < diffs.length; i++)
                            diffs[i] = offers.get(i).getSpecialPriceDiff();
                        return diffs;
                    });

                    offers.forEach(offer -> {
                        int base = offer.getCostA().getCount();
                        int price = random.nextIntBetweenInclusive(1, Math.max(2, base * ModConfig.get().brainwashing_price_multiplier));
                        int currentDiff = offer.getSpecialPriceDiff();
                        offer.addToSpecialPriceDiff((price - base) - currentDiff);
                    });
                } else {
                    int[] diffs = ORIGINAL_PRICE_DIFFS.remove(villagerId);
                    if (diffs != null) {
                        var offers = villager.getOffers();
                        for (int i = 0; i < Math.min(diffs.length, offers.size()); i++) {
                            MerchantOffer offer = offers.get(i);
                            offer.addToSpecialPriceDiff(diffs[i] - offer.getSpecialPriceDiff());
                        }
                    }
                }
            });
        });
    }
}
