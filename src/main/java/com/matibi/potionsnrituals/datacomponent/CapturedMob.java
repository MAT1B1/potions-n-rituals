package com.matibi.potionsnrituals.datacomponent;

import com.matibi.potionsnrituals.item.custom.talisman.CaptureSphereItem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.CustomData;

import java.util.Optional;
import java.util.UUID;

/**
 * Mob enfermé dans une sphère.
 *
 * @param data sauvegarde complète du mob (nom, propriétaire, inventaire, échanges, UUID…) ; absente des anciennes sphères
 */
public record CapturedMob(Optional<Identifier> entityType, Optional<CustomData> data) {

    public static final CapturedMob EMPTY = new CapturedMob(Optional.empty(), Optional.empty());

    public boolean hasMob() {
        return this.entityType.isPresent();
    }

    /** UUID du mob enfermé : il le retrouve à sa libération. */
    public Optional<UUID> mobId() {
        return this.data.flatMap(d -> d.copyTag().read("UUID", UUIDUtil.CODEC));
    }

    public static final Codec<CapturedMob> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.optionalFieldOf("entity_type").forGetter(CapturedMob::entityType),
            CustomData.CODEC.optionalFieldOf("data").forGetter(CapturedMob::data)
    ).apply(instance, CapturedMob::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CapturedMob> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(Identifier.STREAM_CODEC), CapturedMob::entityType,
            ByteBufCodecs.optional(CustomData.STREAM_CODEC), CapturedMob::data,
            CapturedMob::new
    );

    public static void registerTooltip() {
        ItemTooltipCallback.EVENT.register((itemStack, _, _, list) -> {
            if (!(itemStack.getItem() instanceof CaptureSphereItem)) return;
            CapturedMob captured = itemStack.get(ModDataComponents.CAPTURED_MOB);
            if (captured != null && captured.hasMob())
                captured.entityType().ifPresent(id ->
                        list.add(Component.translatable("tooltip.potions-n-rituals.capture_sphere.contains", id.getPath()).withStyle(ChatFormatting.GRAY))
                );
        });
    }
}
