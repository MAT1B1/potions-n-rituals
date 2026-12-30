package com.matibi.potionsnrituals.util;

import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.book.BookCondition;
import com.matibi.potionsnrituals.book.BookPage;
import com.matibi.potionsnrituals.book.BookStructure;
import com.matibi.potionsnrituals.book.Runes;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.network.ServerSyncPayload;
import com.matibi.potionsnrituals.potion.PotionIconHelper;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.RitualText;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.crafting.display.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class BookUtils {
    public static String getIdString(Holder<?> holder) {
        return holder.unwrapKey()
                .map(key -> key.identifier().getPath())
                .orElse("unknown");
    }

    public static String getIdString(Item item) {
        return BuiltInRegistries.ITEM.getResourceKey(item)
                .map(key -> key.identifier().toString())
                .orElse("unknown");
    }

    public static ItemStack getItemStack(Holder<Potion> potion) {
        ItemStack itemStack = new ItemStack(Items.POTION);
        itemStack.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));
        return itemStack;
    }

    public static String getName(Holder<Potion> potion) {
        return getItemStack(potion).getHoverName().getString();
    }

    public static String getName(Item item) {
        return new ItemStack(item).getHoverName().getString();
    }

    public static String getName(ItemStack itemStack) {
        return itemStack.getHoverName().getString();
    }

    public static String getEffectName(Holder<Potion> potion) {
        if (potion == Potions.TURTLE_MASTER)
            return Component.translatable("effect.potions-n-rituals.turtle_master").getString();
        List<MobEffectInstance> effects = potion.value().getEffects();
        if (effects.isEmpty())
            return "Unknown";
        Holder<MobEffect> effect = effects.getFirst().getEffect();
        return Component.translatable(effect.value().getDescriptionId()).getString();
    }

    public static Identifier getEffectTexture(Holder<Potion> potion) {
        Identifier id = PotionIconHelper.getEffectSpriteId(getItemStack(potion));
        return id == null ? ModUtils.id("textures/mob_effect/" + getIdString(potion) + ".png")
                : id.withPrefix("textures/").withSuffix(".png");
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createStandardPage(String id, String title, String body, Object... values) {
        return new BookPage.TextPage(
                id,
                Component.translatable(title),
                body != null ? Component.translatable(body, values) : null
        );
    }

    /** Où trouver un ingrédient. Deux objets au plus : au-delà, les images passeraient sur le texte. */
    @Environment(EnvType.CLIENT)
    public static BookPage createIngredientPage(String id, String title, Item... items) {
        return new BookPage.ImagePage("ingredient_" + id, Component.translatable(title),
                Stream.of(items).map(item -> BookPage.Image.fromItem(new ItemStack(item), 48, 48, null, 0x00000000)).toList(),
                Component.translatable("book.potions-n-rituals.nigredo.ingredient." + id));
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createPotionPage(Holder<Potion> potion, String body) {
        return new BookPage.ImagePage(
               getIdString(potion),
                Component.translatable("§l" + getName(potion)),
                List.of(
                        BookPage.Image.fromItem(getItemStack(potion)),
                        BookPage.Image.fromTexture(getEffectTexture(potion), 64, 64, null, 0xFFE6D8BA)
                ),
                body != null ? Component.translatable(body) : null
        );
    }

    @Environment(EnvType.CLIENT)
    public static void createStoneChapter(BookStructure.Chapter sub, Holder<AlchemicalStone> stone) {
        if (Bans.isItemBanned(ModItems.ALCHEMICAL_STONE) || Bans.isPotionBanned(AlchemicalStone.getPotion(stone))) return;
        sub.page(createStonePage(stone));
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createStonePage(Holder<AlchemicalStone> stone) {
        Holder<Potion> potion = AlchemicalStone.getPotion(stone);
        return new BookPage.ImagePage(
                getIdString(stone),
                Component.translatable("§l" + getName(AlchemicalStone.getItemStack(stone))),
                List.of(
                        BookPage.Image.fromItem(AlchemicalStone.getItemStack(stone)),
                        BookPage.Image.fromTexture(getEffectTexture(potion), 64, 64, null, 0xFFE6D8BA)
                ),
                stoneDescription(stone.value())
        );
    }

    /** Le texte de l'infobulle, suivi de celui de la pierre renforcée quand son action change. Le tout doit tenir sur une page. */
    @Environment(EnvType.CLIENT)
    private static Component stoneDescription(AlchemicalStone stone) {
        String key = AlchemicalStone.descriptionKey(stone.effect(), 0);
        String strongKey = AlchemicalStone.descriptionKey(stone.effect(), 1);
        MutableComponent body = Component.translatable(key).append(".");
        if (!strongKey.equals(key))
            body.append("\n\n")
                    .append(Component.translatable("potion.potency.1").withStyle(ChatFormatting.BOLD))
                    .append(" - ").append(Component.translatable(strongKey)).append(".");
        return body;
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createIllustrationPage(String idString) {
        Identifier id = ModUtils.id("textures/gui/pages/" + idString + ".png");
        return new BookPage.ImagePage(id.getPath(), Component.empty(),
                List.of(
                        BookPage.Image.fromTexture(id,
                                110, 145, null, 0x00000000)
                ), Component.empty());
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createRitualPage(String title, String ritualId, String description) {
        Ritual ritual = RitualManager.getAllRituals().get(ModUtils.id(ritualId));

        if (ritual == null) {
            PotionsNRituals.LOGGER.error("Impossible de créer la page du livre : Le rituel '{}' n'est pas chargé !", ritualId);
            return new BookPage.TextPage(ritualId, Component.translatable(title), Component.literal("§cErreur: Rituel introuvable."));
        }

        String pageId = ritualId.toLowerCase();
        List<BookPage.Image> gridImages = new ArrayList<>();

        Identifier pedestalTexture = ModUtils.id("textures/gui/pedestal.png");

        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null)
            return new BookPage.ImagePage(pageId, Component.translatable(title), gridImages, Component.translatable(description));

        ContextMap contextMap = SlotDisplayContext.fromLevel(mc.level);

        for (String row : ritual.pattern()) {
            for (char c : row.toCharArray()) {
                if (c == ' ') {
                    gridImages.add(new BookPage.Image(null, null, null, 16, 16, "", 0));
                    continue;
                }

                String key = String.valueOf(c);
                Ingredient ing = ritual.keys().get(key);

                if (ing != null && !ing.isEmpty()) {
                    ItemStack stack = ing.display().resolveForFirstStack(contextMap);

                    if (!stack.isEmpty()) {
                        Item item = stack.getItem();
                        Block block = Block.byItem(item);
                        if (block != Blocks.AIR)
                            gridImages.add(BookPage.Image.fromBlockState(block.defaultBlockState()));
                        else
                            gridImages.add(BookPage.Image.compound(pedestalTexture, stack));
                    } else
                        gridImages.add(new BookPage.Image(null, null, null, 16, 16, "", 0));
                } else
                    gridImages.add(new BookPage.Image(null, null, null, 16, 16, "", 0));
            }
        }

        return new BookPage.ImagePage(
                pageId,
                Component.translatable(title),
                gridImages,
                Component.translatable(description)
        );
    }

    /** Le texte dans l'alphabet de la table d'enchantement, qui ne connaît ni accents ni ponctuation. */
    @Environment(EnvType.CLIENT)
    private static Component runes(Component text) {
        String letters = Normalizer.normalize(text.getString(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").replaceAll("[^A-Za-z]+", " ").trim();
        return Component.literal(letters).withStyle(style -> style.withFont(Runes.FONT).withColor(ChatFormatting.DARK_RED));
    }

    /** Fiche tirée des données du rituel (déclencheur, conditions, durée), suivie de sa description si elle est donnée. */
    @Environment(EnvType.CLIENT)
    public static BookPage createRitualSheetPage(Component title, String ritualId, @Nullable String description) {
        MutableComponent body = Component.empty();
        Ritual ritual = RitualManager.getAllRituals().get(ModUtils.id(ritualId));
        if (ritual != null) body.append(RitualText.sheet(ritual));
        if (description != null) {
            if (ritual != null) body.append("\n\n");
            body.append(Component.translatable(description));
        }
        return new BookPage.TextPage(ritualId + "_sheet", title, body);
    }

    @Environment(EnvType.CLIENT)
    public static void createPotionChapter(BookStructure.Chapter sub, Holder<Potion> potion,
                                           String resume, String explanation, String brew, Object... values) {
        if (Bans.isPotionBanned(potion)) return;
        String id = getIdString(potion);
        sub .sealed(new BookCondition.KnowsPotion(potion))
            .page(createPotionPage(potion, resume).onLeftSide())
            .page(createStandardPage(id + "_explanation", "book.potions-n-rituals.page.how_it_works", explanation, values))
            .page(createBrewingPage(
                    id + "_brewing",
                    "book.potions-n-rituals.page.how_to_obtain",
                    potion,
                    brew));
    }

    @Environment(EnvType.CLIENT)
    public static void createRitualChapter(BookStructure.Chapter sub, String title, String ritualId, String description) {
        Ritual ritual = RitualManager.getAllRituals().get(ModUtils.id(ritualId));
        if (ritual != null && Bans.isRitualBanned(ritual)) return;
        // Le motif à gauche, sa fiche en face.
        sub .page(createRitualPage(title, ritualId, "").onLeftSide())
            .page(createRitualSheetPage(runes(Component.translatable(title)), ritualId, description));
    }

    @Environment(EnvType.CLIENT)
    public static void createTalismanChapter(BookStructure.Chapter sub, Item item, String explanation, String recipe) {
        if (Bans.isItemBanned(item)) return;
        String id = getIdString(item);
        sub .page(new BookPage.ImagePage(id, Component.literal("§l" + getName(item)),
                        List.of(BookPage.Image.fromItem(new ItemStack(item))),
                        Component.translatable(explanation)).onLeftSide())
                .page(createCraftingPage(id + "_craft", "book.potions-n-rituals.page.how_to_obtain", item, recipe));
    }

    @Environment(EnvType.CLIENT)
    public static void createTalismanThroughRitualChapter(BookStructure.Chapter sub, Item item, String explanation) {
        if (Bans.isItemBanned(item)) return;
        String id = getIdString(item);
        String idRitual = id.split(":")[1] + "_ritual";
        sub .page(new BookPage.ImagePage(id, Component.literal("§l" + getName(item)),
                        List.of(BookPage.Image.fromItem(new ItemStack(item))),
                        Component.translatable(explanation)).onLeftSide())
                .page(createRitualPage("book.potions-n-rituals.page.how_to_obtain", idRitual, ""))
                .page(createRitualSheetPage(runes(Component.literal(getName(item))), idRitual, null));
    }

    @Environment(EnvType.CLIENT)
    private static RecipeDisplay getRecipeDisplay(Item item, RecipeType<?> targetType) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return null;

        ContextMap contextMap = SlotDisplayContext.fromLevel(mc.level);
        // Les recettes du mod viennent du serveur ; le livre de recettes ne connaît que celles déjà débloquées.
        Stream<RecipeDisplay> unlocked = mc.player.getRecipeBook().getCollections().stream()
                .flatMap(collection -> collection.getRecipes().stream())
                .map(RecipeDisplayEntry::display);

        return Stream.concat(ServerSyncPayload.clientRecipes.stream(), unlocked)
                .filter(display -> targetType == RecipeType.CRAFTING
                        ? display instanceof ShapedCraftingRecipeDisplay || display instanceof ShapelessCraftingRecipeDisplay
                        : targetType == RecipeType.SMELTING && display instanceof FurnaceRecipeDisplay)
                .filter(display -> display.result().resolveForFirstStack(contextMap).is(item))
                .filter(display -> !startsFrom(display, item, contextMap))
                // L'objet tel quel d'abord, avant ses versions teintes.
                .min(Comparator.comparing(display -> !display.result().resolveForFirstStack(contextMap).getComponentsPatch().isEmpty())).orElse(null);
    }

    /** Teindre un objet le redonne : ce n'est pas ainsi qu'on l'obtient. */
    @Environment(EnvType.CLIENT)
    private static boolean startsFrom(RecipeDisplay display, Item item, ContextMap contextMap) {
        List<SlotDisplay> ingredients = switch (display) {
            case ShapedCraftingRecipeDisplay shaped -> shaped.ingredients();
            case ShapelessCraftingRecipeDisplay shapeless -> shapeless.ingredients();
            default -> List.of();
        };
        return ingredients.stream().anyMatch(slot -> slot.resolveForFirstStack(contextMap).is(item));
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createCraftingPage(String pageId, String title, Item item, String description) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return new BookPage.TextPage(pageId, Component.translatable(title), Component.translatable(description));

        RecipeDisplay display = getRecipeDisplay(item, RecipeType.CRAFTING);
        if (display == null)
            return new BookPage.TextPage(pageId, Component.translatable(title), Component.translatable(description));

        ContextMap contextMap = SlotDisplayContext.fromLevel(level);
        ItemStack output = display.result().resolveForFirstStack(contextMap);

        List<ItemStack> inputs = new ArrayList<>();
        if (display instanceof ShapedCraftingRecipeDisplay shaped) {
            // Les ingrédients se suivent selon la largeur de la recette, pas celle de la grille 3x3.
            for (int i = 0; i < 9; i++) {
                int row = i / 3, column = i % 3;
                inputs.add(row < shaped.height() && column < shaped.width()
                        ? shaped.ingredients().get(row * shaped.width() + column).resolveForFirstStack(contextMap)
                        : ItemStack.EMPTY);
            }
        } else if (display instanceof ShapelessCraftingRecipeDisplay shapeless)
            for (SlotDisplay slot : shapeless.ingredients())
                inputs.add(slot.resolveForFirstStack(contextMap));
        else
            return new BookPage.TextPage(pageId, Component.translatable(title), Component.translatable(description));

        while (inputs.size() < 9) inputs.add(ItemStack.EMPTY);
        return new BookPage.RecipePage(pageId, Component.translatable(title), BookPage.Recipe.crafting(inputs, output), Component.translatable(description));
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createFurnacePage(String pageId, String title, Item item, String description) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return new BookPage.TextPage(pageId, Component.translatable(title), Component.translatable(description));

        RecipeDisplay display = getRecipeDisplay(item, RecipeType.SMELTING);
        if (!(display instanceof FurnaceRecipeDisplay furnaceDisplay))
            return new BookPage.TextPage(pageId, Component.translatable(title), Component.translatable(description));

        ContextMap contextMap = SlotDisplayContext.fromLevel(level);
        ItemStack output = furnaceDisplay.result().resolveForFirstStack(contextMap);
        ItemStack input = furnaceDisplay.ingredient().resolveForFirstStack(contextMap);

        return new BookPage.RecipePage(pageId, Component.translatable(title), BookPage.Recipe.furnace(input, output), Component.translatable(description));
    }

    @Environment(EnvType.CLIENT)
    public static BookPage createBrewingPage(String pageId, String title, Holder<Potion> potion, String description) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) return new BookPage.TextPage(pageId, Component.translatable(title), Component.translatable(description));

        ItemStack ingredient = ItemStack.EMPTY;
        ItemStack inputPotion = new ItemStack(Items.POTION);
        inputPotion.set(DataComponents.POTION_CONTENTS, new PotionContents(Potions.WATER));

        ItemStack outputPotion = new ItemStack(Items.POTION);
        outputPotion.set(DataComponents.POTION_CONTENTS, new PotionContents(potion));

        for (ModPotions.Mix mix : ModPotions.bookMixes()) {
            if (!mix.to().equals(potion)) continue;

            inputPotion = new ItemStack(Items.POTION);
            inputPotion.set(DataComponents.POTION_CONTENTS, new PotionContents(mix.from()));
            ingredient = new ItemStack(mix.ingredient());
            break;
        }
        // Née d'un rituel ou d'un raté : pas d'alambic à montrer.
        if (ingredient.isEmpty()) return createStandardPage(pageId, title, description);

        return new BookPage.RecipePage(pageId, Component.translatable(title), BookPage.Recipe.brewing(ingredient, inputPotion, outputPotion), Component.translatable(description));
    }
}
