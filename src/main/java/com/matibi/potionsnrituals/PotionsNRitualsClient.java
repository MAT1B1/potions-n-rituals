package com.matibi.potionsnrituals;

import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntityRenderer;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.entity.ModEntities;
import com.matibi.potionsnrituals.keybind.KeyInputHandler;
import com.matibi.potionsnrituals.renderer.CooldownOverlayRenderer;
import com.matibi.potionsnrituals.renderer.EcholocationOutlines;
import com.matibi.potionsnrituals.renderer.MiasmaBorderRenderer;
import com.matibi.potionsnrituals.renderer.OreSenseOverlayRenderer;
import com.matibi.potionsnrituals.util.ModItemTintSources;
import com.matibi.potionsnrituals.network.CommandPricePayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.WritableRegistry;

public class PotionsNRitualsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(CommandPricePayload.TYPE, (payload, _) ->
				CommandPricePayload.clientPrice = payload.price());
		ClientPlayConnectionEvents.DISCONNECT.register((_, _) -> CommandPricePayload.clientPrice = -1);
		OreSenseOverlayRenderer.register();
		EcholocationOutlines.register();
		CooldownOverlayRenderer.register();
		MiasmaBorderRenderer.register();
		KeyInputHandler.register();
		ModItemTintSources.register();
		ModDataComponents.registerTooltips();

		BrewingCauldronBlock.registerTint();
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.RITUAL_CONTROLLER, NoopRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.PORTAL_BUILDER, NoopRenderer::new);
		EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, ModEntities.CAPTURE_SPHERE, ThrownItemRenderer::new);
		BlockEntityRenderers.register(
				(WritableRegistry<BlockEntityRendererProvider<?, ?>>) BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
				ModBlockEntities.PEDESTAL, PedestalBlockEntityRenderer::new);
	}
}
