package com.matibi.potionsnrituals.util;

import com.matibi.potionsnrituals.config.ModConfig;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * Ce qu'une commande de la Plume recopie avec {@code /clone} ou {@code /item ... from}, jugé comme si c'était écrit dedans :
 * un mot interdit la fait refuser, et les objets d'un bloc copié se paient au prix de {@code /give}.
 */
public final class CopyToll {
    private static final SimpleCommandExceptionType FORBIDDEN =
            new SimpleCommandExceptionType(Component.translatable("screen.potions-n-rituals.command_write.forbidden"));

    /** Arrête une commande jouée à blanc. Jamais montré. */
    private static final SimpleCommandExceptionType STOP = new SimpleCommandExceptionType(Component.empty());

    /** Null hors de la Plume : un opérateur copie ce qu'il veut. */
    private static @Nullable CopyToll current;

    private long items;
    private boolean refused;
    private final boolean dry;

    private CopyToll(boolean dry) {
        this.dry = dry;
    }

    /** Lance la commande en surveillant ce qu'elle copie. */
    public static CopyToll during(Runnable command) {
        return watch(command, false);
    }

    /** Joue la commande à blanc : elle s'arrête dès qu'elle sait ce qu'elle copierait. À réserver à {@link CommandPricing#canPreview}. */
    public static CopyToll preview(Runnable command) {
        return watch(command, true);
    }

    private static CopyToll watch(Runnable command, boolean dry) {
        CopyToll outer = current, toll = new CopyToll(dry);
        current = toll;
        try {
            command.run();
        } finally {
            current = outer;
        }
        return toll;
    }

    /** Appelé pour chaque bloc que /clone s'apprête à copier, avant qu'il ait changé quoi que ce soit. */
    public static void inspect(BlockInWorld block) throws CommandSyntaxException {
        if (current == null) return;
        BlockEntity entity = block.getEntity();
        CompoundTag content = entity == null ? new CompoundTag() : entity.saveCustomOnly(block.getLevel().registryAccess());
        refuse(BuiltInRegistries.BLOCK.getKey(block.getState().getBlock()) + " " + content);
        current.items += count(content);
    }

    /** Les objets que /item s'apprête à recopier : son prix est le même avec ou sans modèle, seul leur nom compte. */
    public static void inspect(Collection<ItemStack> items, HolderLookup.Provider registries) throws CommandSyntaxException {
        if (current == null) return;
        var ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (ItemStack item : items)
            if (!item.isEmpty()) refuse(ItemStack.CODEC.encodeStart(ops, item).result().map(Tag::toString).orElse(""));
        stopIfDry();
    }

    /** Appelé quand tout ce qui sera copié a été vu, et que rien n'a encore changé. */
    public static void stopIfDry() throws CommandSyntaxException {
        if (current != null && current.dry) throw STOP.create();
    }

    private static void refuse(String written) throws CommandSyntaxException {
        if (!CommandPricing.hasForbiddenWord(written, ModConfig.get().quill_forbidden_words)) return;
        current.refused = true;
        throw FORBIDDEN.create();
    }

    public boolean refused() {
        return refused;
    }

    /** Part de la vie max à payer en plus du prix de la commande. */
    public float multiplier() {
        return CommandPricing.itemsCost(items);
    }

    /** Tous les objets d'une donnée, y compris ceux rangés dans une boîte de shulker ou un sac. */
    private static long count(Tag tag) {
        long inside = 0;
        if (tag instanceof ListTag list)
            for (Tag child : list) inside += count(child);
        if (!(tag instanceof CompoundTag compound)) return inside;
        for (Tag child : compound.values()) inside += count(child);
        int stack = compound.getInt("count").orElse(0);
        boolean item = compound.getString("id").map(Identifier::tryParse).filter(BuiltInRegistries.ITEM::containsKey).isPresent();
        return item && stack > 0 ? stack * (1 + inside) : inside;
    }
}
