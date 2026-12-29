package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.ToDoubleFunction;

/**
 * Effet qui change des attributs d'un montant lu dans la config au moment où il s'applique.
 * {@code addAttributeModifier} ne convient pas : il veut un nombre dès la création des effets, avant le chargement de la config.
 */
public abstract class AttributeEffect extends MobEffect {

    private record Change(Holder<Attribute> attribute, Identifier id, ToDoubleFunction<ModConfig> amount,
                          ToDoubleFunction<ModConfig> least, AttributeModifier.Operation operation) {
        AttributeModifier at(int amplifier) {
            ModConfig config = ModConfig.get();
            return new AttributeModifier(id, Math.max(amount.applyAsDouble(config) * (amplifier + 1), least.applyAsDouble(config)), operation);
        }
    }

    private final List<Change> changes = new ArrayList<>();

    protected AttributeEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    /** Montant au niveau I ; chaque niveau l'ajoute encore une fois. */
    protected void change(Holder<Attribute> attribute, String id, AttributeModifier.Operation operation, ToDoubleFunction<ModConfig> amount) {
        this.changes.add(new Change(attribute, ModUtils.id(id), amount, _ -> Double.NEGATIVE_INFINITY, operation));
    }

    /** Le cas courant : une part de la valeur totale, 0.5 pour +50 %. */
    protected void scale(Holder<Attribute> attribute, String id, ToDoubleFunction<ModConfig> amount) {
        change(attribute, id, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, amount);
    }

    /** Une perte qui s'arrête à {@code least}, quel que soit le niveau. */
    protected void scale(Holder<Attribute> attribute, String id, ToDoubleFunction<ModConfig> amount, ToDoubleFunction<ModConfig> least) {
        this.changes.add(new Change(attribute, ModUtils.id(id), amount, least, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    @Override
    public void createModifiers(int amplifier, @NonNull BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        this.changes.forEach(change -> consumer.accept(change.attribute(), change.at(amplifier)));
    }

    @Override
    public void addAttributeModifiers(@NonNull AttributeMap attributes, int amplifier) {
        for (Change change : this.changes) {
            AttributeInstance instance = attributes.getInstance(change.attribute());
            if (instance != null) instance.addOrReplacePermanentModifier(change.at(amplifier));
        }
    }

    @Override
    public void removeAttributeModifiers(@NonNull AttributeMap attributes) {
        for (Change change : this.changes) {
            AttributeInstance instance = attributes.getInstance(change.attribute());
            if (instance != null) instance.removeModifier(change.id());
        }
    }
}
