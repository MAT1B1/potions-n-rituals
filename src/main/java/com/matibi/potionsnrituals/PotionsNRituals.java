package com.matibi.potionsnrituals;

import com.matibi.potionsnrituals.advancement.MilestoneTrigger;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.command.ModCommands;
import com.matibi.potionsnrituals.command.test.ModTests;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.effect.GhostWalkItemBlocker;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.custom.BerserkEffect;
import com.matibi.potionsnrituals.effect.custom.CounterEffect;
import com.matibi.potionsnrituals.effect.custom.LoveEffect;
import com.matibi.potionsnrituals.effect.custom.PetrificationEffect;
import com.matibi.potionsnrituals.effect.helper.ActiveEffectHandler;
import com.matibi.potionsnrituals.effect.helper.MachinePace;
import com.matibi.potionsnrituals.effect.helper.MagnetBlocks;
import com.matibi.potionsnrituals.effect.helper.RedstoneAura;
import com.matibi.potionsnrituals.effect.helper.SealedBlocks;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import com.matibi.potionsnrituals.effect.custom.brainwashing.DisorientMobHandler;
import com.matibi.potionsnrituals.effect.custom.brainwashing.DisorientVillagerHandler;
import com.matibi.potionsnrituals.effect.custom.ResurrectionEffect;
import com.matibi.potionsnrituals.effect.helper.HeldEffects;
import com.matibi.potionsnrituals.entity.ModEntities;
import com.matibi.potionsnrituals.group.ModItemGroups;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.talisman.DecoyItem;
import com.matibi.potionsnrituals.item.custom.talisman.LockItem;
import com.matibi.potionsnrituals.item.custom.talisman.TalismanItem;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.UseStoneDispenseBehavior;
import com.matibi.potionsnrituals.item.custom.FillEchoBottleDispenseBehavior;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.network.ModNetworking;
import com.matibi.potionsnrituals.potion.BreakablePotions;
import com.matibi.potionsnrituals.particle.ModParticles;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.recipe.ModRecipeSerializer;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.RitualTriggerManager;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.util.ModMobDrops;
import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.util.TickManager;
import com.matibi.potionsnrituals.world.LightningAttractor;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PotionsNRituals implements ModInitializer {
	public static final String MOD_ID = "potions-n-rituals";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");
		// La config doit être chargée avant tout enregistrement qui lit ses valeurs (potions, items).
		ModConfig.register();
		ModNetworking.register();
		MilestoneTrigger.register();
		ModPotions.register();
		ModEffects.register();
		ModParticles.register();
		UseStoneDispenseBehavior.register();
		FillEchoBottleDispenseBehavior.register();
		ModItems.register();
		ModAlchemicalStone.register();
		ModRecipeSerializer.register();
		ModItemGroups.register();
		ModDataComponents.register();
		ModBlocks.register();
		ModBlockEntities.register();
		ModEntities.register();
		RitualTriggerManager.register();
		ModDimensions.register();
		ModAttachments.register();
		AgingManager.register();
		MiasmaManager.register();
		HorcruxManager.register();
		ModCommands.register();
		if (FabricLoader.getInstance().isDevelopmentEnvironment())
			ModTests.registerAll();
		TickManager.initialize();
		LightningAttractor.register();

		ResourceLoader.get(PackType.SERVER_DATA)
				.registerReloadListener(
						ModUtils.id("rituals_manager"),
						new RitualManager()
				);
		ResourceLoader.get(PackType.SERVER_DATA)
				.registerReloadListener(ModUtils.id("ritual_stagings"), new StagingManager());

		ServerLifecycleEvents.SERVER_STARTING.register(server ->
				RitualManager.decodeRituals(server.registryAccess()));
		ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, _, success) -> {
			if (success)
				RitualManager.decodeRituals(server.registryAccess());
		});

		TalismanItem.registerEvents();
		DecoyItem.registerEvents();
		LockItem.blockChest();
		ResurrectionEffect.registerDeathHandler();
		BerserkEffect.registerDeathHandler();
		BerserkEffect.registerExhaustion();
		LoveEffect.registerPeace();
		PetrificationEffect.registerImmunity();
		BreakablePotions.register();
		CounterEffect.register();
		Bans.register();
		DisorientMobHandler.register();
		DisorientVillagerHandler.register();

		GhostWalkItemBlocker.register();
		ActiveEffectHandler.register();
		HeldEffects.register();
		RedstoneAura.register();
		MachinePace.register();
		MagnetBlocks.register();
		SealedBlocks.register();
		TimeBubbles.register();
		ModMobDrops.register();
	}
}
