package com.matibi.potionsnrituals.datacomponent;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.util.ExtraCodecs;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

public final class ModDataComponents {
    private ModDataComponents() {
    }

    public static final DataComponentType<ImbuedEffect> IMBUED_EFFECT = register("imbued_effect",
            builder -> builder
                    .persistent(ImbuedEffect.CODEC)
                    .networkSynchronized(ImbuedEffect.STREAM_CODEC));

    public static final DataComponentType<TalismanCharge> TALISMAN_CHARGE = register("talisman_charge",
            builder -> builder
                    .persistent(TalismanCharge.CODEC)
                    .networkSynchronized(TalismanCharge.STREAM_CODEC));

    public static final DataComponentType<List<PersonalBookmark>> PERSONAL_BOOKMARKS = register("personal_bookmarks",
            builder -> builder
                    .persistent(PersonalBookmark.CODEC.listOf())
                    .networkSynchronized(PersonalBookmark.STREAM_CODEC.apply(ByteBufCodecs.list())));

    public static final DataComponentType<Integer> BAG_ID = register("bag_id",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    public static final DataComponentType<ReturnLocation> RETURN_LOCATION = register("return_location",
            builder -> builder
                    .persistent(ReturnLocation.CODEC)
                    .networkSynchronized(ReturnLocation.STREAM_CODEC));

    public static final DataComponentType<Integer> INDEX = register("index",
            builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    /** Points d'une bouteille d'XP remplie à une réserve ; une bouteille sans ce nombre reste celle du jeu. */
    public static final DataComponentType<Integer> STORED_XP = register("stored_xp",
            builder -> builder
                    .persistent(ExtraCodecs.POSITIVE_INT)
                    .networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final DataComponentType<UUID> LOCK_ID = register("lock_id",
            builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));

    /** Identifiant d'un Horcruxe objet / bloc (voir {@code HorcruxManager}). */
    public static final DataComponentType<UUID> HORCRUX_ID = register("horcrux_id",
            builder -> builder
                    .persistent(UUIDUtil.CODEC)
                    .networkSynchronized(UUIDUtil.STREAM_CODEC));

    public static final DataComponentType<CapturedMob> CAPTURED_MOB = register("captured_mob",
            builder -> builder
                    .persistent(CapturedMob.CODEC)
                    .networkSynchronized(CapturedMob.STREAM_CODEC));

    private static <T> DataComponentType<T> register(String id, UnaryOperator<DataComponentType.Builder<T>> op) {
        return Registry.register(
                BuiltInRegistries.DATA_COMPONENT_TYPE,
                ModUtils.id(id),
                op.apply(DataComponentType.builder()).build()
        );
    }

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering data components for " + PotionsNRituals.MOD_ID);
    }

    public static void registerTooltips() {
        TalismanCharge.registerTooltip();
        ImbuedEffect.registerTooltip();
        PersonalBookmark.registerTooltip();
        CapturedMob.registerTooltip();
        ItemTooltipCallback.EVENT.register((stack, _, _, lines) -> {
            Integer points = stack.get(STORED_XP);
            if (points != null) lines.add(Component.translatable("tooltip.potions-n-rituals.stored_xp", points).withStyle(ChatFormatting.GRAY));
        });
    }
}