package com.matibi.potionsnrituals.book;

import com.matibi.potionsnrituals.book.BookCondition.HadItem;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Les pages scellées des livres : l'id de la page, et ce qui l'ouvre (voir {@link BookCondition}).
 * Pour en sceller une autre, une ligne ici suffit. Les pages des potions n'y sont pas :
 * chacune ferme son propre chapitre (voir {@link BookStructure.Chapter#sealed}).
 */
public final class BookSeals {
    private BookSeals() {}

    private static final BookCondition STONE = new HadItem(ModItems.PHILOSOPHERS_STONE);

    private static final Map<String, BookCondition> SEALS = Map.ofEntries(
            // Les rituels permanents : le motif, puis sa fiche.
            Map.entry("potion_perm_health_ritual", STONE),
            Map.entry("potion_perm_health_ritual_sheet", STONE),
            Map.entry("potion_perm_strength_ritual", STONE),
            Map.entry("potion_perm_strength_ritual_sheet", STONE),
            Map.entry("potion_perm_speed_ritual", STONE),
            Map.entry("potion_perm_speed_ritual_sheet", STONE),
            Map.entry("potion_infinity_ritual", STONE),
            Map.entry("potion_infinity_ritual_sheet", STONE),
            // Les Horcruxes.
            Map.entry("alchemical_nail_craft", STONE),
            Map.entry("horcrux_bind", STONE),
            Map.entry("horcrux_protection", STONE),
            Map.entry("horcrux_backlash", STONE)
    );

    private static final Set<Item> AWAITED = SEALS.values().stream()
            .filter(HadItem.class::isInstance).map(seal -> ((HadItem) seal).item())
            .collect(Collectors.toUnmodifiableSet());

    public static Map<String, BookCondition> all() {
        return SEALS;
    }

    /** Seuls ces objets sont retenus : noter tout ce que le joueur ramasse ne servirait à rien. */
    static boolean isAwaited(Item item) {
        return AWAITED.contains(item);
    }

    /** La page telle que ce joueur peut la lire. */
    static BookPage apply(BookPage page, Player player) {
        BookCondition seal = page.id() == null ? null : SEALS.get(page.id());
        return seal == null ? page : apply(page, seal, player);
    }

    static BookPage apply(BookPage page, BookCondition seal, Player player) {
        if (seal.met(player)) return page;
        return page instanceof BookPage.SidedPage(BookPage inner, BookPage.Side side)
                ? new BookPage.SidedPage(new BookPage.SealedPage(inner), side)
                : new BookPage.SealedPage(page);
    }
}
