package com.matibi.potionsnrituals;

import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseModel;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntityRenderer;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import com.matibi.potionsnrituals.entity.ModEntities;
import com.matibi.potionsnrituals.group.ModItemGroups;
import com.matibi.potionsnrituals.keybind.KeyInputHandler;
import com.matibi.potionsnrituals.renderer.CooldownOverlayRenderer;
import com.matibi.potionsnrituals.renderer.EcholocationOutlines;
import com.matibi.potionsnrituals.renderer.MiasmaBorderRenderer;
import com.matibi.potionsnrituals.renderer.OreSenseOverlayRenderer;
import com.matibi.potionsnrituals.particle.RingParticle;
import com.matibi.potionsnrituals.renderer.RitualControllerRenderer;
import com.matibi.potionsnrituals.util.ModItemTintSources;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.network.ServerSyncPayload;
import com.matibi.potionsnrituals.network.QuillPricePayload;
import com.matibi.potionsnrituals.network.TimeBubblePayload;
import com.matibi.potionsnrituals.screen.CommandWriteScreen;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.staging.Stage;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.chat.Component;

import java.util.List;

public class PotionsNRitualsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(ServerSyncPayload.TYPE, (payload, context) -> {
			ServerSyncPayload.clientRecipes = payload.recipes();
			// En solo, le client lit déjà la config et les rituels du serveur.
			if (context.client().hasSingleplayerServer()) return;
			ModConfig.useRemote(payload.config());
			StagingManager.useRemote(payload.stagings());
			RitualManager.useRemote(payload.rituals(), context.player().registryAccess());
			ModItemGroups.refresh();
		});
		ClientPlayNetworking.registerGlobalReceiver(QuillPricePayload.TYPE, (payload, context) -> {
			if (context.client().gui.screen() instanceof CommandWriteScreen screen) screen.receivePrice(payload);
		});
		ClientPlayNetworking.registerGlobalReceiver(TimeBubblePayload.TYPE, (payload, context) ->
				TimeBubbles.receive(context.player().level(), payload));
		ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> {
			ServerSyncPayload.clientRecipes = List.of();
			ModConfig.forgetRemote();
			RitualManager.forgetRemote();
			StagingManager.forgetRemote();
			TimeBubbles.forgetRemote();
			ModItemGroups.refresh();
		});
		OreSenseOverlayRenderer.register();
		EcholocationOutlines.register();
		CooldownOverlayRenderer.register();
		MiasmaBorderRenderer.register();
		RingParticle.register();
		Stage.lightning = RitualControllerRenderer::strike;
		KeyInputHandler.register();
		ModItemTintSources.register();
		ModDataComponents.registerTooltips();
		AlchemicalStone.registerTooltip();
		ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
			if (Bans.isBanned(stack)) lines.add(Component.translatable("tooltip.potions-n-rituals.banned").withStyle(ChatFormatting.RED));
		});

		BrewingCauldronBlock.registerTint();
		PedestalBlock.registerTint();
		DisguiseModel.register();
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.RITUAL_CONTROLLER, RitualControllerRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.PORTAL_BUILDER, NoopRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CAPTURE_SPHERE, ThrownItemRenderer::new);
		BlockEntityRenderers.register(
				(WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
				ModBlockEntities.PEDESTAL, PedestalBlockEntityRenderer::new);
	}
}
