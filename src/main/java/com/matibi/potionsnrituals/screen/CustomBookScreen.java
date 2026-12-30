package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.book.BookPage;
import com.matibi.potionsnrituals.book.Runes;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.datacomponent.PersonalBookmark;
import com.matibi.potionsnrituals.network.UpdateBookmarksPayload;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.StringDecomposer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

public class CustomBookScreen extends Screen {

    private static final Identifier BOOK_TEXTURE = ModUtils.id("textures/gui/book.png");

    private static final int TEXTURE_WIDTH = 281;
    private static final int TEXTURE_HEIGHT = 180;

    private static final int BG_WIDTH = TEXTURE_WIDTH;
    private static final int BG_HEIGHT = TEXTURE_HEIGHT;

    private static final int HALF_WIDTH = TEXTURE_WIDTH / 2;

    private static final int LINE_HEIGHT = 10;
    private static final int OUTER_MARGIN = 20;
    private static final int INNER_MARGIN = 18;
    private static final int TEXT_MARGIN_Y = 14;

    public static final int PAGE_CONTENT_WIDTH = HALF_WIDTH - OUTER_MARGIN - INNER_MARGIN;

    private static final int TITLE_COLOR = 0xFF1A1A1A;
    private static final int TEXT_COLOR = 0xFF000000;
    private static final int CAPTION_COLOR = 0xFF3A3A3A;

    private static final int TITLE_GAP = 6;
    private static final int IMAGE_GAP = 8;
    private static final int CAPTION_GAP = 2;

    private static final int HIDDEN_COLOR = 0xFFE6D8BA;
    private static final int HIDDEN_GLYPH_COLOR = 0xFFAA00AA;
    private static final int IMAGE_BLOCK_GAP = 6;
    private static final int MAX_IMAGE_HEIGHT = 150;

    private static final Identifier SLOT_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/container/slot.png");

    private static final Identifier ARROW_BACK_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/widget/page_backward.png");
    private static final Identifier ARROW_BACK_HIGHLIGHTED = Identifier.withDefaultNamespace("textures/gui/sprites/widget/page_backward_highlighted.png");
    private static final Identifier ARROW_FORWARD_TEXTURE = Identifier.withDefaultNamespace("textures/gui/sprites/widget/page_forward.png");
    private static final Identifier ARROW_FORWARD_HIGHLIGHTED = Identifier.withDefaultNamespace("textures/gui/sprites/widget/page_forward_highlighted.png");
    private static final int ARROW_TEX_WIDTH = 23;
    private static final int ARROW_TEX_HEIGHT = 13;
    private static final int ARROW_BOTTOM_OFFSET = 25;

    // Constantes et textures pour les Marque-pages (Bookmarks)
    private static final Identifier BOOKMARK_TEXTURE = ModUtils.id("textures/gui/bookmark.png");
    private static final int BM_TEX_BORDER_1 = 24;
    private static final int BM_TEX_BORDER_2 = 73;

    private final ItemStack stack;
    private final InteractionHand hand;
    private final List<PersonalBookmark> personalBookmarks;
    private final float[] bookmarkAnimations = new float[6];

    private int pickAvailableColor() {
        for (int color : PersonalBookmark.ALLOWED_COLORS) {
            boolean used = personalBookmarks.stream().anyMatch(bm -> bm.color() == color);
            if (!used) return color;
        }
        return PersonalBookmark.ALLOWED_COLORS[0]; // ne devrait jamais arriver (max = PersonalBookmark.ALLOWED_COLORS.length)
    }

    private List<BookPage> paginatedPages;
    private final List<BookPage> originalPages;
    private final int[] originalToPaginatedIndex;
    private int spreadIndex;

    private BookPage currentLeft;
    private BookPage currentRight;

    private List<FormattedCharSequence> leftBodyLines;
    private List<FormattedCharSequence> rightBodyLines;

    private int leftTextStartY;
    private int rightTextStartY;

    public CustomBookScreen(Component title, List<BookPage> pages, ItemStack stack, InteractionHand hand) {
        super(title);
        if (pages == null || pages.isEmpty()) {
            throw new IllegalArgumentException("pages ne peut pas être vide");
        }
        this.originalPages = List.copyOf(pages);
        this.originalToPaginatedIndex = new int[this.originalPages.size()];
        this.spreadIndex = 0;
        this.stack = stack;
        this.hand = hand;
        this.personalBookmarks = new ArrayList<>(stack.getOrDefault(ModDataComponents.PERSONAL_BOOKMARKS, List.of()));
    }

    private void syncBookmarksToStack() {
        List<PersonalBookmark> snapshot = List.copyOf(personalBookmarks);
        this.stack.set(ModDataComponents.PERSONAL_BOOKMARKS, snapshot); // feedback immédiat côté client
        ClientPlayNetworking.send(new UpdateBookmarksPayload(this.hand, snapshot)); // copie autoritaire -> sauvegardée
    }

    @Override
    protected void init() {
        super.init();
        this.paginatedPages = computePagination();
        updateCurrentSpread();
    }

    private List<BookPage> computePagination() {
        List<BookPage> result = new java.util.ArrayList<>();
        int maxTotalHeight = BG_HEIGHT - (TEXT_MARGIN_Y * 2) - 10;

        for (int i = 0; i < this.originalPages.size(); i++) {
            BookPage originalPage = this.originalPages.get(i);
            // Vérifié ici et non à la construction : un texte trop long ajoute des pages, selon la langue.
            if (originalPage instanceof BookPage.SidedPage(BookPage page, BookPage.Side side)) {
                if (!side.accepts(result.size()))
                    result.add(new BookPage.EmptyPage());
                originalPage = page;
            }
            this.originalToPaginatedIndex[i] = result.size();

            result.addAll(paginate(originalPage, maxTotalHeight));
        }
        return result;
    }

    /** La page, suivie de celles que son texte déborde. */
    private List<BookPage> paginate(BookPage page, int maxTotalHeight) {
        if (page instanceof BookPage.SealedPage sealed) return paginateSealed(sealed, maxTotalHeight);

        Component text = getPageBodyText(page);
        List<FormattedCharSequence> allLines = text != null ? wrap(text) : List.of();
        int occupiedHeight = calculateTextStartY(page, TEXT_MARGIN_Y) - TEXT_MARGIN_Y;
        int linesForFirstPage = Math.max(0, (maxTotalHeight - occupiedHeight) / LINE_HEIGHT);
        if (allLines.size() <= linesForFirstPage) return List.of(page);

        List<BookPage> result = new ArrayList<>();
        result.add(withBody(page, linesToComponent(allLines.subList(0, linesForFirstPage))));
        int linesPerPageLater = maxTotalHeight / LINE_HEIGHT;
        for (int index = linesForFirstPage; index < allLines.size(); index += linesPerPageLater) {
            int end = Math.min(index + linesPerPageLater, allLines.size());
            result.add(new BookPage.TextPage(null, null, linesToComponent(allLines.subList(index, end))));
        }
        return result;
    }

    /** Scellée, une page occupe autant de place qu'ouverte : la desceller ne décale aucun marque-page. */
    private List<BookPage> paginateSealed(BookPage.SealedPage sealed, int maxTotalHeight) {
        List<BookPage> result = new ArrayList<>();
        result.add(hide(sealed, maxTotalHeight));
        int size = paginate(sealed.page(), maxTotalHeight).size();
        while (result.size() < size) result.add(new BookPage.EmptyPage());
        return result;
    }

    /** La même page, en runes : titre, texte, images et recette. Rien n'y dit comment l'ouvrir. */
    private BookPage hide(BookPage.SealedPage sealed, int maxTotalHeight) {
        // Toujours les mêmes runes pour une même page.
        Random runes = new Random(String.valueOf(sealed.id()).hashCode());
        Component title = Runes.title(sealed.id(), sealed.title());
        BookPage hidden = switch (sealed.page()) {
            case BookPage.ImagePage i -> new BookPage.ImagePage(i.id(), title, hideImages(i.images(), runes), null);
            case BookPage.RecipePage r -> new BookPage.RecipePage(r.id(), title, hideRecipe(r.recipe(), runes), null);
            case BookPage page -> new BookPage.TextPage(page.id(), title, null);
        };

        Component body = getPageBodyText(sealed.page());
        if (body == null) return hidden;
        int lines = (maxTotalHeight - calculateTextStartY(hidden, 0)) / LINE_HEIGHT;
        String words = Runes.scramble(body.getString(), runes);
        // Un texte qui déborde s'arrête en bas de la page.
        while (!words.isEmpty() && wrap(Runes.write(words)).size() > lines)
            words = words.substring(0, Math.max(0, Math.max(words.lastIndexOf(' '), words.lastIndexOf('\n'))));
        return withBody(hidden, Runes.write(words).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** Tient la place d'un objet ou d'une image scellés. Jamais affiché tel quel : sa quantité dit quelle rune dessiner. */
    private static ItemStack hidden(Random runes) {
        return new ItemStack(Items.BARRIER, 1 + runes.nextInt(26));
    }

    private static boolean isHidden(@Nullable ItemStack stack) {
        return stack != null && stack.is(Items.BARRIER);
    }

    /** Un cadre par image. Les cases vides d'un motif sont cachées aussi : elles le trahiraient. */
    private List<BookPage.Image> hideImages(List<BookPage.Image> images, Random runes) {
        if (images.isEmpty()) return images;
        int slotWidth = imageSlotWidth(imageColumns(images.size()));
        int tallest = tallestImage(images, slotWidth);
        return images.stream().map(img -> {
            int width = isBlank(img) ? tallest : img.width();
            int height = isBlank(img) ? tallest : img.height();
            return BookPage.Image.fromItem(hidden(runes), width, height, null, HIDDEN_COLOR);
        }).toList();
    }

    private static BookPage.Recipe hideRecipe(BookPage.Recipe recipe, Random runes) {
        int slots = recipe.type() == BookPage.Recipe.Type.CRAFTING ? 9 : 2;
        return new BookPage.Recipe(recipe.type(), Stream.generate(() -> hidden(runes)).limit(slots).toList(), hidden(runes));
    }

    /** L'objet, ou une rune à la place de ce qui est scellé. */
    private void drawItem(GuiGraphicsExtractor graphics, ItemStack stack) {
        if (!isHidden(stack)) {
            graphics.item(stack, 0, 0);
            return;
        }
        FormattedCharSequence glyph = Runes.write(String.valueOf((char) ('a' + stack.getCount() - 1))).getVisualOrderText();
        graphics.pose().pushMatrix();
        graphics.pose().translate(8 - this.font.width(glyph) * 0.7f, 3);
        graphics.pose().scale(1.4f, 1.4f);
        graphics.text(this.font, glyph, 0, 0, HIDDEN_GLYPH_COLOR, false);
        graphics.pose().popMatrix();
    }

    private @Nullable Component getPageBodyText(BookPage page) {
        return switch (page) {
            case BookPage.TextPage t -> t.bodyText();
            case BookPage.ImagePage i -> i.bodyText();
            case BookPage.RecipePage r -> r.bodyText();
            case BookPage.SidedPage s -> getPageBodyText(s.page());
            case BookPage.SealedPage s -> getPageBodyText(s.page());
            case BookPage.EmptyPage _ -> null;
        };
    }

    private BookPage withBody(BookPage page, Component body) {
        return switch (page) {
            case BookPage.TextPage t -> new BookPage.TextPage(t.id(), t.title(), body);
            case BookPage.ImagePage i -> new BookPage.ImagePage(i.id(), i.title(), i.images(), body);
            case BookPage.RecipePage r -> new BookPage.RecipePage(r.id(), r.title(), r.recipe(), body);
            case BookPage.SidedPage s -> withBody(s.page(), body);
            case BookPage.SealedPage s -> s;
            case BookPage.EmptyPage e -> e;
        };
    }

    private Component linesToComponent(List<FormattedCharSequence> lines) {
        MutableComponent base = Component.empty();
        for (int i = 0; i < lines.size(); i++) {
            lines.get(i).accept((_, style, codePoint) -> {
                base.append(Component.translatable(new String(Character.toChars(codePoint))).withStyle(style));
                return true;
            });
            if (i < lines.size() - 1) {
                base.append("\n");
            }
        }
        return base;
    }

    private void updateCurrentSpread() {
        this.currentLeft = paginatedPages.get(spreadIndex);
        this.currentRight = (spreadIndex + 1 < paginatedPages.size()) ? paginatedPages.get(spreadIndex + 1) : null;

        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN));

        this.leftBodyLines = wrapBody(currentLeft);
        this.rightBodyLines = wrapBody(currentRight);
    }

    private List<FormattedCharSequence> wrapBody(@Nullable BookPage page) {
        if (page == null) return List.of();

        Component text = getPageBodyText(page);
        if (text == null) return List.of();
        return wrap(text);
    }

    /**
     * Les codes § deviennent de vrais styles avant la coupe : sinon, sur une ligne coupée en plein mot coloré,
     * §r revient à cette couleur au lieu de la couleur normale.
     */
    private List<FormattedCharSequence> wrap(Component text) {
        MutableComponent styled = Component.empty();
        StringBuilder run = new StringBuilder();
        Style[] runStyle = {Style.EMPTY};
        StringDecomposer.iterateFormatted(text, Style.EMPTY, (_, style, codePoint) -> {
            if (!style.equals(runStyle[0])) {
                styled.append(Component.literal(run.toString()).withStyle(runStyle[0]));
                run.setLength(0);
                runStyle[0] = style;
            }
            run.appendCodePoint(codePoint);
            return true;
        });
        styled.append(Component.literal(run.toString()).withStyle(runStyle[0]));
        return this.font.split(styled, PAGE_CONTENT_WIDTH);
    }

    private boolean hasPrevSpread() {
        return spreadIndex - 2 >= 0;
    }

    private boolean hasNextSpread() {
        return spreadIndex + 2 < paginatedPages.size();
    }

    private void goPrev() {
        if (hasPrevSpread()) {
            spreadIndex -= 2;
            updateCurrentSpread();
        }
    }

    private void goNext() {
        if (hasNextSpread()) {
            spreadIndex += 2;
            updateCurrentSpread();
        }
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float a = graphics.partialTicks();

        int x = (this.width - BG_WIDTH) / 2;
        int y = (this.height - BG_HEIGHT) / 2;

        // --- 1. DESSIN DES MARQUE-PAGES GAUCHES (Derrière le livre) ---
        int leftVisibleRest = 4;
        int leftVisibleHover = 14;

        // ==========================================
        // A. SOMMAIRE (Bord Gauche Haut - Rouge)
        // ==========================================
        int leftBmhY = y + 15;
        int leftRestX = x - leftVisibleRest;

        int leftBoxX = leftRestX + (BM_TEX_BORDER_1 - BM_TEX_BORDER_2) / 2;
        int leftBoxY = leftBmhY + (BM_TEX_BORDER_1 + BM_TEX_BORDER_2) / 2 - BM_TEX_BORDER_1;

        int leftBmHoverX = leftBoxX - (int) bookmarkAnimations[0];
        boolean hoverLeftBm = isInside(mouseX, mouseY, leftBmHoverX, leftBoxY, x - leftBmHoverX, BM_TEX_BORDER_1);

        float targetExtLeft = hoverLeftBm ? (leftVisibleHover - leftVisibleRest) : 0f;
        bookmarkAnimations[0] = Mth.lerp(a * 0.22f, bookmarkAnimations[0], targetExtLeft);
        int finalLeftX = leftRestX - (int) bookmarkAnimations[0];

        graphics.pose().pushMatrix();
        graphics.pose().translate(finalLeftX, leftBmhY);
        graphics.pose().translate(BM_TEX_BORDER_1 / 2f, BM_TEX_BORDER_2 / 2f);
        graphics.pose().rotate((float) Math.toRadians(-90));
        graphics.pose().translate(-BM_TEX_BORDER_1 / 2f, -BM_TEX_BORDER_2 / 2f);
        graphics.blit(GuiPipeline.TEXTURED, BOOKMARK_TEXTURE, 0, 0, 0, 0, BM_TEX_BORDER_1, BM_TEX_BORDER_2, BM_TEX_BORDER_1, BM_TEX_BORDER_2, 0xFFFF5555);
        graphics.pose().popMatrix();


        // ==========================================
        // B. BOUTON AJOUTER "+" (Bord Gauche Bas - Vert)
        // ==========================================
        int addBmhY = y + 92;
        int addRestX = x - leftVisibleRest;

        int addBoxX = addRestX + (BM_TEX_BORDER_1 - BM_TEX_BORDER_2) / 2;
        int addBoxY = addBmhY + (BM_TEX_BORDER_2 - BM_TEX_BORDER_1) / 2;

        int addBmHoverX = addBoxX - (int) bookmarkAnimations[1];
        boolean hoverAddBm = isInside(mouseX, mouseY, addBmHoverX, addBoxY, x - addBmHoverX, BM_TEX_BORDER_1);

        float targetExtAdd = hoverAddBm ? (leftVisibleHover - leftVisibleRest) : 0f;
        bookmarkAnimations[1] = Mth.lerp(a * 0.22f, bookmarkAnimations[1], targetExtAdd);
        int finalAddX = addRestX - (int) bookmarkAnimations[1];

        graphics.pose().pushMatrix();
        graphics.pose().translate(finalAddX, addBmhY);
        graphics.pose().translate(BM_TEX_BORDER_1 / 2f, BM_TEX_BORDER_2 / 2f);
        graphics.pose().rotate((float) Math.toRadians(-90));
        graphics.pose().translate(-BM_TEX_BORDER_1 / 2f, -BM_TEX_BORDER_2 / 2f);
        graphics.blit(GuiPipeline.TEXTURED, BOOKMARK_TEXTURE, 0, 0, 0, 0, BM_TEX_BORDER_1, BM_TEX_BORDER_2, BM_TEX_BORDER_1, BM_TEX_BORDER_2, 0xFF55FF55);
        graphics.pose().popMatrix();


        // --- 2. DESSIN DES MARQUE-PAGES DU DESSUS (Derrière le livre) ---
        int topVisibleRest = 24;  // Nombre de pixels visibles au repos
        int topVisibleHover = 36; // Nombre de pixels visibles au survol

        int personalCount = personalBookmarks.size();
        int bmStartX = x + 35;
        int bmGapX = 30;
        for (int i = 0; i < personalCount; i++) {
            PersonalBookmark bookmark = personalBookmarks.get(i);
            int bmX = bmStartX + (i * bmGapX);
            int bmRestY = y - topVisibleRest;
            int bmHoverY = bmRestY - (int) bookmarkAnimations[2 + i];
            boolean hoverPerso = isInside(mouseX, mouseY, bmX, bmHoverY, BM_TEX_BORDER_1, y - bmHoverY);
            boolean onThisPage = bookmark.pageIndex() == this.spreadIndex;
            boolean showDelete = hoverPerso && onThisPage;

            float targetExtPerso = hoverPerso ? (topVisibleHover - topVisibleRest) : 0f;
            bookmarkBookmarksAnimation(i, targetExtPerso, a);
            int finalPersoY = bmRestY - (int)bookmarkAnimations[2 + i];

            int bmColor = showDelete ? 0xFFDD3333 : bookmark.color();
            graphics.blit(GuiPipeline.TEXTURED, BOOKMARK_TEXTURE, bmX, finalPersoY, 0, 0, BM_TEX_BORDER_1, BM_TEX_BORDER_2, BM_TEX_BORDER_1, BM_TEX_BORDER_2, bmColor);

            if (showDelete) {
                int visibleHeight = topVisibleRest + (int) bookmarkAnimations[2 + i];
                int crossX = bmX + (BM_TEX_BORDER_1 - this.font.width("✕")) / 2 + 1;
                int crossY = y - (visibleHeight / 2) - 4;
                graphics.text(this.font, "✕", crossX, crossY, 0xFFFFFFFF, false);
            }
        }

        // --- 3. DESSIN DE LA TEXTURE DU LIVRE PRINCIPAL (Par-dessus) ---
        graphics.blit(GuiPipeline.TEXTURED, BOOK_TEXTURE, x, y, 0, 0, TEXTURE_WIDTH, TEXTURE_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);

        // --- 4. TEXTE DU BOUTON "+" ---
        int plusX = finalAddX - 10;
        int plusY = addBmhY + (BM_TEX_BORDER_2 / 2) - 3;
        graphics.text(this.font, "+", plusX, plusY, 0xFFFFFFFF, true);

        // Rendu des pages internes
        int leftX = x + OUTER_MARGIN;
        this.leftTextStartY = calculateTextStartY(currentLeft, y + TEXT_MARGIN_Y);
        Style hoveredStyleLeft = getStyleAt(mouseX, mouseY, leftX, leftTextStartY, leftBodyLines);
        ItemStack hoveredLeftItem = drawPage(graphics, currentLeft, leftBodyLines, leftX, y + TEXT_MARGIN_Y, hoveredStyleLeft, mouseX, mouseY);

        int rightX = x + HALF_WIDTH + INNER_MARGIN;
        this.rightTextStartY = calculateTextStartY(currentRight, y + TEXT_MARGIN_Y);
        Style hoveredStyleRight = getStyleAt(mouseX, mouseY, rightX, rightTextStartY, rightBodyLines);
        ItemStack hoveredRightItem = drawPage(graphics, currentRight, rightBodyLines, rightX, y + TEXT_MARGIN_Y, hoveredStyleRight, mouseX, mouseY);

        drawArrows(graphics, x, y, mouseX, mouseY);

        // Bulle flottante avec le nom de l'item -> dessinée en tout dernier, par-dessus le reste.
        ItemStack hoveredRecipeItem = hoveredLeftItem != null ? hoveredLeftItem : hoveredRightItem;
        if (hoveredRecipeItem != null) {
            List<ClientTooltipComponent> tooltipLines = List.of(
                    ClientTooltipComponent.create(hoveredRecipeItem.getHoverName().getVisualOrderText())
            );
            graphics.tooltip(this.font, tooltipLines, mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null, 0);
        }
    }

    private void bookmarkBookmarksAnimation(int i, float target, float a) {
        bookmarkAnimations[2 + i] = Mth.lerp(a * 0.22f, bookmarkAnimations[2 + i], target);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int x = (this.width - BG_WIDTH) / 2;
        int y = (this.height - BG_HEIGHT) / 2;

        int arrowY = y + BG_HEIGHT - ARROW_BOTTOM_OFFSET;
        int arrow_margin = OUTER_MARGIN + 10;
        int leftArrowX = x + arrow_margin;
        int rightArrowX = x + BG_WIDTH - arrow_margin - ARROW_TEX_WIDTH;

        if (hasPrevSpread() && isInside(mouseX, mouseY, leftArrowX, arrowY, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT)) {
            goPrev();
            return true;
        }
        if (hasNextSpread() && isInside(mouseX, mouseY, rightArrowX, arrowY, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT)) {
            goNext();
            return true;
        }

        // INTERCEPTION CLIC : Marque-page Sommaire (Gauche Haut)
        int leftVisibleRest = 4;
        int leftBmhY = y + 15;
        int leftRestX = x - leftVisibleRest;
        int leftBoxX = leftRestX + (BM_TEX_BORDER_1 - BM_TEX_BORDER_2) / 2;
        int leftBoxY = leftBmhY + (BM_TEX_BORDER_1 + BM_TEX_BORDER_2) / 2 - BM_TEX_BORDER_1;

        int leftBmClickX = leftBoxX - (int) bookmarkAnimations[0];
        if (isInside(mouseX, mouseY, leftBmClickX, leftBoxY, x - leftBmClickX, BM_TEX_BORDER_1)) {
            jumpToPage(0);
            return true;
        }

        // INTERCEPTION CLIC : Marque-page Création / "+" (Gauche Bas)
        int addBmhY = y + 92;
        int addRestX = x - leftVisibleRest;
        int addBoxX = addRestX + (BM_TEX_BORDER_1 - BM_TEX_BORDER_2) / 2;
        int addBoxY = addBmhY + (BM_TEX_BORDER_2 - BM_TEX_BORDER_1) / 2;
        int addBmClickX = addBoxX - (int) bookmarkAnimations[1];
        if (isInside(mouseX, mouseY, addBmClickX, addBoxY, x - addBmClickX, BM_TEX_BORDER_1)) {
            if (personalBookmarks.size() < PersonalBookmark.ALLOWED_COLORS.length
                    && personalBookmarks.stream().noneMatch(bm -> bm.pageIndex() == this.spreadIndex)) {
                personalBookmarks.add(new PersonalBookmark(this.spreadIndex, pickAvailableColor()));
                syncBookmarksToStack();
            }
            return true;
        }

        // INTERCEPTION CLIC : Marque-pages Personnels (Haut)
        int personalCount = personalBookmarks.size();
        int bmStartX = x + 35;
        int bmGapX = 30;
        int topVisibleRest = 24;
        int bmRestY = y - topVisibleRest;
        for (int i = 0; i < personalCount; i++) {
            int bmX = bmStartX + (i * bmGapX);
            int bmClickY = bmRestY - (int) bookmarkAnimations[2 + i];
            if (isInside(mouseX, mouseY, bmX, bmClickY, BM_TEX_BORDER_1, y - bmClickY)) {
                PersonalBookmark bookmark = personalBookmarks.get(i);
                int targetPage = bookmark.pageIndex();
                if (targetPage == this.spreadIndex)
                    removePersonalBookmark(i);
                else
                    jumpToPage(targetPage);
                return true;
            }
        }

        Style styleLeft = getStyleAt(mouseX, mouseY, x + OUTER_MARGIN, leftTextStartY, leftBodyLines);
        if (handleStyleClick(styleLeft)) return true;

        if (currentRight != null) {
            Style styleRight = getStyleAt(mouseX, mouseY, x + HALF_WIDTH + INNER_MARGIN, rightTextStartY, rightBodyLines);
            if (handleStyleClick(styleRight)) return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    private void jumpToPage(int targetPage) {
        if (targetPage >= 0 && targetPage < paginatedPages.size()) {
            this.spreadIndex = (targetPage % 2 == 0) ? targetPage : targetPage - 1;
            updateCurrentSpread();
        }
    }

    private void removePersonalBookmark(int index) {
        personalBookmarks.remove(index);
        for (int k = index; k < personalBookmarks.size(); k++) {
            bookmarkAnimations[2 + k] = bookmarkAnimations[2 + k + 1];
        }
        bookmarkAnimations[2 + personalBookmarks.size()] = 0f;
        syncBookmarksToStack();
    }

    private boolean handleStyleClick(@Nullable Style style) {
        if (style != null && style.getClickEvent() != null) {
            ClickEvent clickEvent = style.getClickEvent();
            if (clickEvent instanceof ClickEvent.ChangePage(int targetPage)) {
                if (targetPage >= 0 && targetPage < originalToPaginatedIndex.length) {
                    int realPage = originalToPaginatedIndex[targetPage];
                    this.spreadIndex = (realPage % 2 == 0) ? realPage : realPage - 1;
                    updateCurrentSpread();
                    return true;
                }
            }
        }
        return false;
    }

    private int calculateTextStartY(@Nullable BookPage page, int startY) {
        if (page == null) return startY;
        int cursorY = startY;

        Component title = page.title();
        if (title != null) {
            int titleLines = this.font.split(title, PAGE_CONTENT_WIDTH).size();
            cursorY += (titleLines * LINE_HEIGHT) + TITLE_GAP;
        }

        cursorY = switch (page) {
            case BookPage.ImagePage imgPage -> {
                if (!imgPage.images().isEmpty()) {
                    yield cursorY + simulateDrawImages(imgPage.images()) + IMAGE_BLOCK_GAP;
                }
                yield cursorY;
            }
            case BookPage.RecipePage recPage -> {
                int recipeHeight;
                switch (recPage.recipe().type()) {
                    case CRAFTING -> recipeHeight = 56;
                    case FURNACE ->  recipeHeight = 22;
                    case BREWING -> recipeHeight = 50;
                    default -> recipeHeight = 40;
                }
                yield cursorY + recipeHeight + 12;
            }
            default -> cursorY;
        };

        return cursorY;
    }

    private static int imageColumns(int count) {
        return count > 2 ? (int) Math.sqrt(count) : count;
    }

    private static int imageSlotWidth(int columns) {
        return (PAGE_CONTENT_WIDTH - (columns - 1) * IMAGE_GAP) / columns;
    }

    /** Une case vide d'un motif. */
    private static boolean isBlank(BookPage.Image img) {
        return img.texture() == null && img.itemStack() == null && img.blockState() == null;
    }

    private static int tallestImage(List<BookPage.Image> images, int slotWidth) {
        int tallest = 0;
        for (BookPage.Image img : images) {
            if (isBlank(img)) continue;
            float ratio = (float) img.height() / img.width();
            tallest = Math.max(tallest, Math.min(MAX_IMAGE_HEIGHT, Math.round(Math.min(slotWidth, img.width()) * ratio)));
        }
        return tallest > 0 ? tallest : slotWidth;
    }

    private int simulateDrawImages(List<BookPage.Image> images) {
        int columns = imageColumns(images.size());
        int rows = Math.ceilDiv(images.size(), columns);
        int slotWidth = imageSlotWidth(columns);
        int maxCaptionLineCount = 0;

        for (BookPage.Image img : images) {
            String caption = img.caption();
            if (caption != null && !caption.isEmpty()) {
                maxCaptionLineCount = Math.max(maxCaptionLineCount, this.font.split(Component.translatable(caption), slotWidth).size());
            }
        }
        int captionBlockHeight = maxCaptionLineCount > 0 ? CAPTION_GAP + maxCaptionLineCount * LINE_HEIGHT : 0;
        return rows * tallestImage(images, slotWidth) + (rows - 1) * IMAGE_GAP + captionBlockHeight;
    }

    private void drawArrows(GuiGraphicsExtractor graphics, int x, int y, int mouseX, int mouseY) {
        int arrowY = y + BG_HEIGHT - ARROW_BOTTOM_OFFSET;
        int arrow_margin = OUTER_MARGIN + 10;
        int leftArrowX = x + arrow_margin;
        int rightArrowX = x + BG_WIDTH - arrow_margin - ARROW_TEX_WIDTH;

        if (hasPrevSpread()) {
            boolean hover = isInside(mouseX, mouseY, leftArrowX, arrowY, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT);
            Identifier tex = hover ? ARROW_BACK_HIGHLIGHTED : ARROW_BACK_TEXTURE;
            graphics.blit(GuiPipeline.TEXTURED, tex, leftArrowX, arrowY, 0, 0, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT);
        }
        if (hasNextSpread()) {
            boolean hover = isInside(mouseX, mouseY, rightArrowX, arrowY, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT);
            Identifier tex = hover ? ARROW_FORWARD_HIGHLIGHTED : ARROW_FORWARD_TEXTURE;
            graphics.blit(GuiPipeline.TEXTURED, tex, rightArrowX, arrowY, 0, 0, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT, ARROW_TEX_WIDTH, ARROW_TEX_HEIGHT);
        }
    }

    private boolean isInside(double mouseX, double mouseY, int rx, int ry, int rw, int rh) {
        return mouseX >= rx && mouseX < rx + rw && mouseY >= ry && mouseY < ry + rh;
    }

    private @Nullable ItemStack drawPage(GuiGraphicsExtractor graphics, @Nullable BookPage page, List<FormattedCharSequence> bodyLines, int pageX, int startY, @Nullable Style hoveredStyle, int mouseX, int mouseY) {
        if (page == null) return null;

        int cursorY = startY;

        Component title = page.title();
        if (title != null) {
            List<FormattedCharSequence> titleLines = this.font.split(title, PAGE_CONTENT_WIDTH);
            for (FormattedCharSequence titleLine : titleLines) {
                graphics.text(this.font, titleLine, pageX, cursorY, TITLE_COLOR, false);
                cursorY += LINE_HEIGHT;
            }
            cursorY += TITLE_GAP;
        }

        ItemStack hoveredItem = null;
        switch (page) {
            case BookPage.ImagePage imgPage -> {
                if (!imgPage.images().isEmpty())
                    hoveredItem = drawImages(graphics, imgPage.images(), pageX, cursorY, mouseX, mouseY);
            }
            case BookPage.RecipePage recPage ->
                    hoveredItem = drawRecipeLayout(graphics, recPage.recipe(), pageX, cursorY, mouseX, mouseY);
            default -> {}
        }

        cursorY = calculateTextStartY(page, startY);

        for (FormattedCharSequence line : bodyLines) {
            FormattedCharSequence finalLine = getSequence(hoveredStyle, line);

            if (cursorY < startY + BG_HEIGHT - TEXT_MARGIN_Y - 10) {
                graphics.text(this.font, finalLine, pageX, cursorY, TEXT_COLOR, false);
                cursorY += LINE_HEIGHT;
            }
        }

        return isHidden(hoveredItem) ? null : hoveredItem;
    }

    private @Nullable ItemStack drawRecipeLayout(GuiGraphicsExtractor graphics, BookPage.Recipe recipe, int pageX, int startY, int mouseX, int mouseY) {
        ItemStack hovered = null;
        int arrowColor = 0xFF8B8B8B;
        int slotSize = 20;
        float bigScale = 1.3f;
        float scale = slotSize / 18.0f;

        int itemOffset = Math.round(scale);
        int gridWidth = 3 * slotSize;
        int actualBigSize = Math.round(18 * scale * bigScale);
        int bigItemOffset = Math.round(scale * bigScale);
        int arrowWidth = 6;

        switch (recipe.type()) {
            case CRAFTING -> {
                int totalWidth = gridWidth + 8 + arrowWidth + 8 + actualBigSize;
                int startX = pageX + 4 + (PAGE_CONTENT_WIDTH - totalWidth) / 2;

                for (int row = 0; row < 3; row++) {
                    for (int col = 0; col < 3; col++) {
                        int index = row * 3 + col;
                        int slotX = startX + (col * slotSize);
                        int slotY = startY + (row * slotSize);

                        graphics.pose().pushMatrix();
                        graphics.pose().translate(slotX, slotY);
                        graphics.pose().scale(scale, scale);
                        graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                        graphics.pose().popMatrix();

                        if (index < recipe.inputs().size()) {
                            ItemStack stack = recipe.inputs().get(index);
                            if (stack != null && !stack.isEmpty()) {
                                graphics.pose().pushMatrix();
                                graphics.pose().translate(slotX + itemOffset, slotY + itemOffset);
                                graphics.pose().scale(scale, scale);
                                drawItem(graphics, stack);
                                graphics.pose().popMatrix();

                                if (isInside(mouseX, mouseY, slotX, slotY, slotSize, slotSize)) {
                                    hovered = stack;
                                }
                            }
                        }
                    }
                }

                int arrowX = startX + gridWidth + 8;
                int arrowY = startY + slotSize + (slotSize / 2) - 5;

                graphics.text(this.font, "➔", arrowX, arrowY, arrowColor, false);

                int outputX = arrowX + 14;
                int outputY = startY + slotSize - ((actualBigSize - slotSize) / 2);

                graphics.pose().pushMatrix();
                graphics.pose().translate(outputX, outputY);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                graphics.pose().popMatrix();

                graphics.pose().pushMatrix();
                graphics.pose().translate(outputX + bigItemOffset, outputY + bigItemOffset);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                drawItem(graphics, recipe.output());
                graphics.pose().popMatrix();

                if (!recipe.output().isEmpty() && isInside(mouseX, mouseY, outputX, outputY, actualBigSize, actualBigSize)) {
                    hovered = recipe.output();
                }
            }
            case FURNACE -> {
                int totalWidth = slotSize + arrowWidth + 8 + actualBigSize + 8 + arrowWidth + slotSize;
                int startX = pageX + (PAGE_CONTENT_WIDTH - totalWidth) / 2 - 7;
                int centerY = startY + 10;
                int slotY = centerY - (slotSize / 2);

                graphics.pose().pushMatrix();
                graphics.pose().translate(startX, slotY);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                graphics.pose().popMatrix();

                if (!recipe.inputs().isEmpty() && !recipe.inputs().getFirst().isEmpty()) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(startX + itemOffset, slotY + itemOffset);
                    graphics.pose().scale(scale * bigScale, scale * bigScale);
                    drawItem(graphics, recipe.inputs().getFirst());
                    graphics.pose().popMatrix();

                    if (isInside(mouseX, mouseY, startX, slotY, actualBigSize, actualBigSize)) {
                        hovered = recipe.inputs().getFirst();
                    }
                }

                int leftArrowX = startX + slotSize + 11;
                int arrowTextY = centerY + 1;
                graphics.text(this.font, "➔", leftArrowX, arrowTextY, arrowColor, false);

                int furnaceX = leftArrowX + arrowWidth + 6;
                int furnaceY = centerY - (slotSize / 2);

                graphics.pose().pushMatrix();
                graphics.pose().translate(furnaceX, furnaceY);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.item(new ItemStack(Blocks.FURNACE), 0, 0);
                graphics.pose().popMatrix();

                int rightArrowX = furnaceX + actualBigSize + 2;
                graphics.text(this.font, "➔", rightArrowX, arrowTextY, arrowColor, false);

                int outputX = rightArrowX + arrowWidth + 7;
                int outputY = centerY - (slotSize / 2);

                graphics.pose().pushMatrix();
                graphics.pose().translate(outputX, outputY);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                graphics.pose().popMatrix();

                graphics.pose().pushMatrix();
                graphics.pose().translate(outputX + itemOffset, outputY + itemOffset);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                drawItem(graphics, recipe.output());
                graphics.pose().popMatrix();

                if (!recipe.output().isEmpty() && isInside(mouseX, mouseY, outputX, outputY, actualBigSize, actualBigSize)) {
                    hovered = recipe.output();
                }
            }
            case BREWING -> {
                int totalWidth = slotSize + arrowWidth + 8 + actualBigSize + 8 + arrowWidth + slotSize;
                int startX = pageX + (PAGE_CONTENT_WIDTH - totalWidth) / 2 - 6;

                int centerY = startY + 25;
                int arrowTextY = centerY - 2;

                int input1Y = centerY - actualBigSize - 2;
                int input2Y = centerY + 2;

                graphics.pose().pushMatrix();
                graphics.pose().translate(startX, input1Y);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                graphics.pose().popMatrix();

                if (!recipe.inputs().isEmpty() && !recipe.inputs().getFirst().isEmpty()) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(startX + itemOffset, input1Y + itemOffset);
                    graphics.pose().scale(scale * bigScale, scale * bigScale);
                    drawItem(graphics, recipe.inputs().getFirst());
                    graphics.pose().popMatrix();

                    if (isInside(mouseX, mouseY, startX, input1Y, actualBigSize, actualBigSize)) {
                        hovered = recipe.inputs().getFirst();
                    }
                }

                graphics.pose().pushMatrix();
                graphics.pose().translate(startX, input2Y);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                graphics.pose().popMatrix();

                if (recipe.inputs().size() > 1 && !recipe.inputs().get(1).isEmpty()) {
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(startX + itemOffset, input2Y + itemOffset);
                    graphics.pose().scale(scale * bigScale, scale * bigScale);
                    drawItem(graphics, recipe.inputs().get(1));
                    graphics.pose().popMatrix();

                    if (isInside(mouseX, mouseY, startX, input2Y, actualBigSize, actualBigSize)) {
                        hovered = recipe.inputs().get(1);
                    }
                }

                int leftArrowX = startX + slotSize + 12;
                graphics.text(this.font, "➔", leftArrowX, arrowTextY, arrowColor, false);

                int brewingX = leftArrowX + arrowWidth + 2;
                int brewingY = centerY - (actualBigSize / 2);

                graphics.pose().pushMatrix();
                graphics.pose().translate(brewingX, brewingY);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.item(new ItemStack(Blocks.BREWING_STAND), 0, 0);
                graphics.pose().popMatrix();

                int rightArrowX = brewingX + actualBigSize - 1;
                graphics.text(this.font, "➔", rightArrowX, arrowTextY, arrowColor, false);

                int outputX = rightArrowX + arrowWidth + 7;
                int outputY = centerY - (actualBigSize / 2);

                graphics.pose().pushMatrix();
                graphics.pose().translate(outputX, outputY);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                graphics.blit(GuiPipeline.TEXTURED, SLOT_TEXTURE, 0, 0, 0, 0, 18, 18, 18, 18);
                graphics.pose().popMatrix();

                graphics.pose().pushMatrix();
                graphics.pose().translate(outputX + bigItemOffset, outputY + bigItemOffset);
                graphics.pose().scale(scale * bigScale, scale * bigScale);
                drawItem(graphics, recipe.output());
                graphics.pose().popMatrix();

                if (!recipe.output().isEmpty() && isInside(mouseX, mouseY, outputX, outputY, actualBigSize, actualBigSize)) {
                    hovered = recipe.output();
                }
            }
        }

        return hovered;
    }

    private @Nullable ItemStack drawImages(GuiGraphicsExtractor graphics, List<BookPage.Image> images, int pageX, int startY, int mouseX, int mouseY) {
        int count = images.size();
        int columns = imageColumns(count);
        int rows = Math.ceilDiv(count, columns);

        int slotWidth = imageSlotWidth(columns);
        int maxDrawHeight = 0;

        int[] drawW = new int[count];
        int[] drawH = new int[count];

        for (int i = 0; i < count; i++) {
            BookPage.Image img = images.get(i);
            if (isBlank(img)) {
                drawW[i] = slotWidth;
                drawH[i] = slotWidth;
                continue;
            }

            float ratio = (float) img.height() / img.width();
            int w = Math.min(slotWidth, img.width());
            int h = Math.min(MAX_IMAGE_HEIGHT, Math.round(w * ratio));
            if (h == MAX_IMAGE_HEIGHT)
                w = Math.round(h / ratio);
            drawW[i] = w;
            drawH[i] = h;
            maxDrawHeight = Math.max(maxDrawHeight, h);
        }

        @SuppressWarnings("unchecked")
        List<FormattedCharSequence>[] captionLines = new List[count];
        int maxCaptionLineCount = 0;
        for (int i = 0; i < count; i++) {
            String caption = images.get(i).caption();
            if (caption != null && !caption.isEmpty()) {
                captionLines[i] = this.font.split(Component.translatable(caption), slotWidth);
                maxCaptionLineCount = Math.max(maxCaptionLineCount, captionLines[i].size());
            } else
                captionLines[i] = List.of();
        }

        int captionStartY = startY + (rows * maxDrawHeight) + ((rows - 1) * IMAGE_GAP) + CAPTION_GAP;
        ItemStack hoveredItem = null;

        for (int i = 0; i < count; i++) {
            BookPage.Image img = images.get(i);

            int col = i % columns;
            int row = i / columns;

            int w = drawW[i];
            int h = drawH[i];

            int cellX = pageX + col * (slotWidth + IMAGE_GAP);
            int cellY = startY + row * (maxDrawHeight + IMAGE_GAP);

            int imgX = cellX + (slotWidth - w) / 2;
            int imgY = cellY + (maxDrawHeight - h) / 2;

            if (isBlank(img))
                continue;

            if ((img.bgColor() & 0xFF000000) != 0) {
                graphics.fill(imgX - 1, imgY, imgX + w + 1, imgY + h, img.bgColor());
                graphics.fill(imgX, imgY - 1, imgX + w, imgY, img.bgColor());
                graphics.fill(imgX, imgY + h, imgX + w, imgY + h + 1, img.bgColor());
            }

            if (img.blockState() != null) {
                ItemStack blockItem = img.blockState().getBlock().asItem().getDefaultInstance();
                float scaleX = w / 16f;
                float scaleY = h / 16f;
                graphics.pose().pushMatrix();
                graphics.pose().translate(imgX, imgY);
                graphics.pose().scale(scaleX, scaleY);
                graphics.item(blockItem, 0, 0);
                graphics.pose().popMatrix();

                if (isInside(mouseX, mouseY, imgX, imgY, w, h))
                    hoveredItem = img.blockState().getBlock().asItem().getDefaultInstance();
            } else if (img.itemStack() != null) {
                if (img.texture() != null) {
                    float scaleX = (float) w / img.width();
                    float scaleY = (float) h / img.height();
                    graphics.pose().pushMatrix();
                    graphics.pose().translate(imgX, imgY);
                    graphics.pose().scale(scaleX, scaleY);
                    graphics.blit(GuiPipeline.TEXTURED, img.texture(), 0, 0, 0, 0, img.width(), img.height(), img.width(), img.height());
                    graphics.pose().popMatrix();
                }
                float scaleX = w / 16f;
                float scaleY = h / 16f;
                graphics.pose().pushMatrix();
                graphics.pose().translate(imgX, imgY);
                graphics.pose().scale(scaleX, scaleY);
                drawItem(graphics, img.itemStack());
                graphics.pose().popMatrix();

                if (isInside(mouseX, mouseY, imgX, imgY, w, h))
                    hoveredItem = img.itemStack();
            } else {
                float scaleX = (float) w / img.width();
                float scaleY = (float) h / img.height();
                graphics.pose().pushMatrix();
                graphics.pose().translate(imgX, imgY);
                graphics.pose().scale(scaleX, scaleY);
                graphics.blit(GuiPipeline.TEXTURED, img.texture(), 0, 0, 0, 0, img.width(), img.height(), img.width(), img.height());
                graphics.pose().popMatrix();
            }

            int lineY = captionStartY;
            for (FormattedCharSequence line : captionLines[i]) {
                int lineWidth = this.font.width(line);
                int lineX = cellX + (slotWidth - lineWidth) / 2;
                graphics.text(this.font, line, lineX, lineY, CAPTION_COLOR, false);
                lineY += LINE_HEIGHT;
            }
        }
        return hoveredItem;
    }

    @Nullable
    private Style getStyleAt(double mouseX, double mouseY, int pageX, int startY, List<FormattedCharSequence> bodyLines) {
        int cursorY = startY;
        for (FormattedCharSequence line : bodyLines) {
            if (mouseY >= cursorY && mouseY < cursorY + LINE_HEIGHT) {
                if (mouseX >= pageX && mouseX < pageX + PAGE_CONTENT_WIDTH) {
                    int relativeX = (int) (mouseX - pageX);

                    Style[] foundStyle = new Style[]{null};
                    MutableFloat currentWidth = new MutableFloat();

                    line.accept((_, style, codePoint) -> {
                        String character = new String(Character.toChars(codePoint));
                        float charWidth = this.font.width(character);

                        if (currentWidth.addAndGet(charWidth) > relativeX) {
                            foundStyle[0] = style;
                            return false;
                        }
                        return true;
                    });
                    return foundStyle[0];
                }
            }
            cursorY += LINE_HEIGHT;
        }
        return null;
    }

    private static FormattedCharSequence getSequence(@Nullable Style hoveredStyle, FormattedCharSequence line) {
        FormattedCharSequence finalLine = line;

        if (hoveredStyle != null && hoveredStyle.getClickEvent() instanceof ClickEvent.ChangePage(int page2)) {
            finalLine = (sink) -> line.accept((index, style, codePoint) -> {
                if (style.getClickEvent() instanceof ClickEvent.ChangePage(int page1) && page1 == page2)
                    return sink.accept(index, style.withUnderlined(true), codePoint);
                return sink.accept(index, style, codePoint);
            });
        }
        return finalLine;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}