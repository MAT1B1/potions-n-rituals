package com.matibi.potionsnrituals.util;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import net.minecraft.core.Holder;

public class AttributeUtils {
    private static final Identifier HEALTH_BONUS_ID = ModUtils.id("max_health_bonus");
    private static final Identifier STRENGTH_BONUS_ID = ModUtils.id("strength_bonus");
    private static final Identifier SPEED_BONUS_ID = ModUtils.id("speed_bonus");

    /** Garde-fous : la vie max ne descend jamais sous 1 cœur et les bonus permanents restent bornés. */
    private static final double MIN_MAX_HEALTH = 2.0D;
    private static final double MAX_HEALTH_BONUS = 80.0D;
    private static final double MAX_STRENGTH_BONUS = 20.0D;
    private static final double MAX_SPEED_BONUS = 0.3D;

    /** Vrai si le joueur peut perdre toute cette vie max et garder au moins un cœur. Un bonus passager (vieillesse, effet) ne paie pas. */
    public static boolean canLoseHealth(Player player, double amount) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null || amount <= 0) return true;
        AttributeModifier bonus = attr.getModifier(HEALTH_BONUS_ID);
        double own = attr.getBaseValue() + (bonus == null ? 0 : bonus.amount());
        return Math.min(own, attr.getValue()) - amount >= MIN_MAX_HEALTH;
    }

    public static void changeHealthBy(Player player, double delta) {
        AttributeInstance attr = player.getAttribute(Attributes.MAX_HEALTH);
        if (attr == null) return;

        applyBonus(attr, HEALTH_BONUS_ID, delta, MIN_MAX_HEALTH - attr.getBaseValue(), MAX_HEALTH_BONUS);

        if (player.getHealth() > player.getMaxHealth())
            player.setHealth(player.getMaxHealth());
    }

    public static void changeStrengthBy(Player player, double delta) {
        change(player, Attributes.ATTACK_DAMAGE, STRENGTH_BONUS_ID, delta, -MAX_STRENGTH_BONUS, MAX_STRENGTH_BONUS);
    }

    public static void changeSpeedBy(Player player, double delta) {
        change(player, Attributes.MOVEMENT_SPEED, SPEED_BONUS_ID, delta, -MAX_SPEED_BONUS, MAX_SPEED_BONUS);
    }

    private static void change(Player player, Holder<Attribute> attribute, Identifier id, double delta, double min, double max) {
        AttributeInstance attr = player.getAttribute(attribute);
        if (attr == null) return;
        applyBonus(attr, id, delta, min, max);
    }

    private static void applyBonus(AttributeInstance attr, Identifier id, double delta, double min, double max) {
        var existing = attr.getModifier(id);
        double newAmount = delta;

        if (existing != null) {
            newAmount += existing.amount();
            attr.removeModifier(id);
        }

        newAmount = Math.clamp(newAmount, min, max);

        attr.addPermanentModifier(new AttributeModifier(id, newAmount, AttributeModifier.Operation.ADD_VALUE));
    }
}
