package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ConfigCatalog;
import com.matibi.potionsnrituals.config.ConfigCatalog.Chapter;
import com.matibi.potionsnrituals.config.ConfigCatalog.Home;
import com.matibi.potionsnrituals.config.ConfigCatalog.Icon;
import com.matibi.potionsnrituals.config.ConfigCatalog.Page;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.config.Setting;
import com.matibi.potionsnrituals.config.Setting.Choice;
import com.matibi.potionsnrituals.config.Setting.Unit;
import com.matibi.potionsnrituals.effect.helper.OreBlocks;
import com.matibi.potionsnrituals.group.ModItemGroups;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.network.ServerSyncPayload;
import com.matibi.potionsnrituals.screen.ConfigChoices.Option;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.awt.Color;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;

import static com.matibi.potionsnrituals.screen.BookPainter.*;

/**
 * Configuration du mod, en forme de grimoire : la liste à gauche, les réglages à droite, un marque-page par chapitre.
 * Rien n'est écrit dans le fichier avant « Enregistrer ». Ce qui y figure vient de {@link ConfigCatalog}.
 */
public class ConfigBookScreen extends Screen {

    private static final String UI = "config." + PotionsNRituals.MOD_ID + ".ui.";
    private static final Icon QUILL = Icon.of(ModItems.PHOENIX_QUILL);
    private static final int ROW_HEIGHT = 22;
    private static final int CHIP_HEIGHT = 14;
    private static final int PICK_HEIGHT = 19;
    private static final int COLOR_SLIDERS_HEIGHT = 40;
    private static final String[] LEVELS = {"I", "II", "III", "IV"};
    private static final int LEVEL_ROW = 11;

    /** Une ligne de la page de gauche. */
    private record Row(Icon icon, String title, String detail, String value, int valueColor, boolean selected, Runnable open) {}

    /** Un réglage sur la page de droite ; une longue liste peut continuer sur la page suivante. */
    private record Item(Setting setting, String label, List<List<String>> chips, boolean first, boolean last) {}

    private final @Nullable Screen parent;
    /** Changements pas encore enregistrés. */
    private final Map<Setting, Object> edits = new LinkedHashMap<>();
    private final Map<Chapter, Page> selected = new HashMap<>();
    private final Map<String, Float> slides = new HashMap<>();
    private long lastFrame = Util.getMillis();

    /** {@code null} : le chapitre des corrections. */
    private @Nullable Chapter chapter = ConfigCatalog.CHAPTERS.getFirst();
    private String theme = ConfigCatalog.THEMES.getFirst();
    private int leftPage, rightPage, leftPages = 1, rightPages = 1;
    private @Nullable Setting wanted;
    private @Nullable Setting shownFix;
    private boolean leaving;

    private List<Spot> spots = List.of();
    private @Nullable DoubleConsumer dragging;
    private EditBox search;
    private EditBox input;
    private @Nullable Setting editing;
    private @Nullable Setting openColor;
    private final float[] hsb = new float[3];
    /** Bloc dont la couleur est ouverte, et bloc dont on écrit la couleur, dans la liste {@link #editing}. */
    private @Nullable String openBlock, editingBlock;

    /** Liste dont on coche les éléments sur la page de droite. */
    private @Nullable Setting picking;
    private List<Option> options = List.of();
    private EditBox filter;
    private int pickPage, pickPages = 1;

    // Mise en page, recalculée à chaque image.
    private int left, right, top, bottom, pageWidth;

    public ConfigBookScreen(@Nullable Screen parent) {
        super(Component.translatable(UI + "title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        this.search = field(this.search, 64);
        this.search.setResponder(_ -> this.leftPage = 0);
        this.filter = field(this.filter, 64);
        this.filter.setResponder(_ -> this.pickPage = 0);
        this.filter.setVisible(this.picking != null);
        this.input = field(this.input, 256);
        this.input.setVisible(this.editing != null);
        if (this.editing != null) setFocused(this.input);
    }

    private EditBox field(@Nullable EditBox old, int maxLength) {
        EditBox box = new EditBox(this.font, 0, 0, 100, 10, Component.translatable(UI + "search"));
        box.setMaxLength(maxLength);
        box.setBordered(false);
        box.setTextColor(INK);
        box.setTextShadow(false);
        if (old != null) box.setValue(old.getValue());
        return addWidget(box);
    }

    private static String ui(String key, Object... args) {
        return I18n.get(UI + key, args);
    }

    // ── Valeurs ─────────────────────────────────────────────────────────────────────────

    /** Chez un autre, seuls les réglages d'affichage appartiennent au joueur. */
    private static boolean locked(Setting setting) {
        return ModConfig.isRemote() && !setting.isDisplay();
    }

    private static Object saved(Setting setting) {
        return setting.get(locked(setting) ? ModConfig.get() : ModConfig.local());
    }

    private Object value(Setting setting) {
        Object edit = this.edits.get(setting);
        return edit != null ? edit : saved(setting);
    }

    private double number(Setting setting) {
        return (Double) value(setting);
    }

    private boolean changed(Setting setting) {
        return !value(setting).equals(setting.defaultValue());
    }

    private void edit(Setting setting, Object value) {
        if (locked(setting)) return;
        Object clean = setting.clean(value);
        if (clean.equals(saved(setting))) this.edits.remove(setting);
        else this.edits.put(setting, clean);
    }

    private List<Setting> fixes() {
        return ConfigCatalog.homes().keySet().stream().filter(this::changed).toList();
    }

    private void save() {
        this.edits.forEach((setting, value) -> setting.set(ModConfig.local(), value));
        ModConfig.save();
        this.edits.clear();
        ModItemGroups.refresh();
        // Partie ouverte en réseau : les invités lisent la config de l'hôte.
        IntegratedServer server = this.minecraft.getSingleplayerServer();
        if (server != null) server.execute(() -> {
            Bans.enforce(server);
            ServerSyncPayload.sendToAll(server);
        });
        play(Holder.direct(SoundEvents.BOOK_PUT));
    }

    // ── Navigation ──────────────────────────────────────────────────────────────────────

    private void turnTo(Runnable change) {
        flip(change);
        closePicker();
    }

    /** Tourne une page sans quitter la liste à cocher. */
    private void flip(Runnable change) {
        change.run();
        this.leaving = false;
        this.openColor = null;
        this.openBlock = null;
        play(SoundEvents.BOOK_PAGE_TURN);
    }

    private void openChapter(@Nullable Chapter chapter) {
        turnTo(() -> {
            this.chapter = chapter;
            this.leftPage = this.rightPage = 0;
            this.search.setValue("");
        });
    }

    private void openPage(Chapter chapter, Page page, @Nullable Setting setting) {
        turnTo(() -> {
            this.chapter = chapter;
            this.selected.put(chapter, page);
            if (page.theme() != null) this.theme = page.theme();
            this.rightPage = 0;
            this.wanted = setting;
        });
    }

    /** Depuis la recherche ou les corrections : on tourne aussi la page de gauche jusqu'à la bonne ligne. */
    private void jumpTo(Chapter chapter, Page page, @Nullable Setting setting) {
        openPage(chapter, page, setting);
        this.search.setValue("");
        setFocused(null);
        this.leftPage = -1;
    }

    private List<Page> pages(Chapter chapter) {
        List<Page> pages = chapter.pages();
        if (pages.getFirst().theme() == null) return pages;
        return pages.stream().filter(page -> this.theme.equals(page.theme()))
                .sorted(Comparator.comparing(page -> plain(page.title().getString()))).toList();
    }

    private Page page(Chapter chapter) {
        Page page = this.selected.get(chapter);
        return page != null && (page.theme() == null || page.theme().equals(this.theme)) ? page : pages(chapter).getFirst();
    }

    /** Sans accents ni majuscules, pour chercher et trier. */
    private static String plain(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private void play(Holder<SoundEvent> sound) {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound));
    }

    // ── Dessin ──────────────────────────────────────────────────────────────────────────

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        BookPainter p = new BookPainter(graphics, this.font);

        int bookWidth = Math.min(this.width - 76, BOOK_WIDTH), bookHeight = Math.min(this.height - 12, BOOK_HEIGHT);
        int x = (this.width - bookWidth) / 2, y = (this.height - bookHeight) / 2;
        this.left = x + 22;
        this.pageWidth = bookWidth / 2 - 41;
        this.right = x + bookWidth / 2 + 19;
        this.top = y + 17;
        this.bottom = y + bookHeight - 20;

        List<Setting> fixes = fixes();
        drawBookmarks(p, x, y, bookWidth, bookHeight, fixes.size());
        p.book(x, y, bookWidth, bookHeight);
        drawLeft(p, fixes);
        if (this.leaving) drawLeaving(p);
        else if (this.picking != null) drawPicker(p, this.picking);
        else if (this.chapter == null) drawFix(p, fixes);
        else drawPage(p, this.chapter, page(this.chapter));
        this.spots = p.spots;
    }

    private void drawBookmarks(BookPainter p, int bookX, int bookY, int bookWidth, int bookHeight, int fixes) {
        long now = Util.getMillis();
        float progress = 1 - (float) Math.exp(-(now - this.lastFrame) / 45.0);
        this.lastFrame = now;

        int edge = bookX + bookWidth - 3;
        int count = ConfigCatalog.CHAPTERS.size() + 1;
        int step = Math.min(36, (bookHeight - 40) / count);
        for (int i = 0; i < count; i++) {
            Chapter target = i < count - 1 ? ConfigCatalog.CHAPTERS.get(i) : null;
            int y = bookY + 20 + i * step;
            boolean hover = p.over(edge, y, 36, 24);
            int length = slide(target == null ? "fixes" : target.id(), this.chapter == target ? 35 : hover ? 33 : 30, 30, progress);
            p.bookmark(edge, y, length, target == null ? 0xFFDD3333 : target.color(), true);
            p.icon(target == null ? QUILL : target.icon(), edge + length - 27, y + (target != null && target.icon().effect() != null ? 3 : 4), 1);
            if (target == null && fixes > 0) {
                String number = String.valueOf(fixes);
                p.rect(edge + 23, y - 3, p.width(number) + 4, 11, RED);
                p.text(number, edge + 25, y - 1, 0xFFFFFFFF);
            }
            p.click(edge, y, 36, 24, () -> openChapter(target));
            if (hover) p.tooltip(target == null ? ui("fixes") : target.title().getString());
        }

        int y = bookY + 20;
        boolean hover = p.over(bookX - 32, y, 34, 24);
        int length = slide("close", hover ? 30 : 25, 25, progress);
        p.bookmark(bookX + 3, y, length, 0xFFFF5555, false);
        p.text("x", bookX - length + 12, y + 8, 0xFFFFFFFF);
        p.click(bookX - 32, y, 34, 24, this::onClose);
        if (hover) p.tooltip(ui("close"));
    }

    private int slide(String id, int target, int start, float progress) {
        float length = Mth.lerp(progress, this.slides.getOrDefault(id, (float) start), (float) target);
        this.slides.put(id, length);
        return Math.round(length);
    }

    // ── Page de gauche ──────────────────────────────────────────────────────────────────

    private void drawLeft(BookPainter p, List<Setting> fixes) {
        p.text(this.chapter == null ? ui("fixes") : this.chapter.title().getString(), this.left, this.top, RED);
        int searchWidth = Math.min(112, this.pageWidth - 84);
        int searchX = this.left + this.pageWidth - searchWidth;
        this.search.setX(searchX + 2);
        this.search.setY(this.top);
        this.search.setWidth(searchWidth - 2);
        this.search.extractRenderState(p.graphics);
        // L'indice du champ vanilla a toujours une ombre, illisible sur du papier.
        if (this.search.getValue().isEmpty() && !this.search.isFocused()) p.text(ui("search"), searchX + 2, this.top, 0xFFA08A6C);
        p.rect(searchX, this.top + 10, searchWidth, 1, this.search.isFocused() ? RED : LINE);

        int foot = this.bottom - 15;
        int y = this.top + 17;
        String query = plain(this.search.getValue().strip());
        if (!query.isEmpty()) {
            drawRows(p, searchResults(query), y, foot, ui("search.nothing"));
        } else if (this.chapter == null) {
            List<Row> rows = fixes.stream().map(setting -> {
                Home home = ConfigCatalog.homes().get(setting);
                return new Row(home.page().icon(), home.page().title().getString(), SettingText.label(setting), "", RED,
                        setting == shownFix(fixes), () -> turnTo(() -> this.shownFix = setting));
            }).toList();
            drawRows(p, rows, y, foot, ui("fixes.nothing"));
        } else {
            Chapter chapter = this.chapter;
            if (chapter.pages().getFirst().theme() != null) y = drawThemes(p, y);
            Page open = page(chapter);
            drawRows(p, pages(chapter).stream().map(page -> pageRow(chapter, page, page == open)).toList(), y, foot, "");
        }
        drawFooter(p, foot, fixes);
    }

    private Row pageRow(Chapter chapter, Page page, boolean open) {
        int changed = (int) page.settings().stream().filter(this::changed).count();
        int count = page.settings().size();
        String value = changed == 0 ? count == 0 ? "" : String.valueOf(count)
                : this.pageWidth < 200 ? "x" + changed : changed == 1 ? ui("fixed.one") : ui("fixed.many", changed);
        return new Row(page.icon(), page.title().getString(), "", value, changed > 0 ? RED : SOFT, open,
                () -> openPage(chapter, page, null));
    }

    private List<Row> searchResults(String query) {
        List<Row> rows = new ArrayList<>();
        for (Chapter chapter : ConfigCatalog.CHAPTERS)
            for (Page page : chapter.pages()) {
                String title = page.title().getString();
                if (plain(title).contains(query))
                    rows.add(new Row(page.icon(), title, chapter.title().getString(), "", INK, false, () -> jumpTo(chapter, page, null)));
                for (Setting setting : page.settings()) {
                    if (ConfigCatalog.homes().get(setting).page() != page || !plain(SettingText.label(setting)).contains(query)) continue;
                    rows.add(new Row(page.icon(), SettingText.label(setting), chapter.title().getString() + ", " + title,
                            SettingText.format(setting, value(setting)), changed(setting) ? RED : INK, false,
                            () -> jumpTo(chapter, page, setting)));
                }
            }
        return rows;
    }

    /** Onglets des effets, sur deux lignes si la page est étroite. */
    private int drawThemes(BookPainter p, int y) {
        List<String> titles = ConfigCatalog.THEMES.stream().map(id -> ConfigCatalog.themeTitle(id).getString()).toList();
        int total = titles.stream().mapToInt(p::width).sum();
        int gap = (this.pageWidth - total) / (titles.size() - 1);
        boolean twoLines = gap < 6;
        int x = this.left;
        for (int i = 0; i < titles.size(); i++) {
            if (twoLines && i == 3) {
                x = this.left;
                y += 12;
            }
            String id = ConfigCatalog.THEMES.get(i), title = titles.get(i);
            boolean on = id.equals(this.theme), hover = p.over(x - 3, y - 2, p.width(title) + 6, 12);
            p.text(title, x, y, on || hover ? RED : SOFT);
            if (on) p.rect(x, y + 9, p.width(title) - 1, 1, RED);
            p.click(x - 3, y - 2, p.width(title) + 6, 12, () -> turnTo(() -> {
                this.theme = id;
                this.leftPage = this.rightPage = 0;
            }));
            x += p.width(title) + (twoLines ? 12 : gap);
        }
        return y + 14;
    }

    private void drawRows(BookPainter p, List<Row> rows, int y, int foot, String nothing) {
        if (rows.isEmpty()) {
            p.paragraph(nothing, this.left, y + 4, this.pageWidth, SOFT);
            this.leftPages = 1;
            return;
        }
        int perPage = Math.max(1, (foot - y) / ROW_HEIGHT);
        if (rows.size() > perPage) perPage = Math.max(1, (foot - 16 - y) / ROW_HEIGHT);
        this.leftPages = Math.ceilDiv(rows.size(), perPage);
        if (this.leftPage < 0) {
            int open = 0;
            while (open < rows.size() - 1 && !rows.get(open).selected()) open++;
            this.leftPage = open / perPage;
        }
        this.leftPage = Math.clamp(this.leftPage, 0, this.leftPages - 1);
        int first = this.leftPage * perPage;
        for (Row row : rows.subList(first, Math.min(rows.size(), first + perPage))) {
            drawRow(p, row, y);
            y += ROW_HEIGHT;
        }
        drawArrows(p, this.left, foot - 15, this.leftPage, this.leftPages, page -> this.leftPage = page);
    }

    private void drawRow(BookPainter p, Row row, int y) {
        int x = this.left, end = x + this.pageWidth;
        if (row.selected() || p.over(x - 3, y, this.pageWidth + 6, ROW_HEIGHT - 1))
            p.rect(x - 3, y, this.pageWidth + 6, ROW_HEIGHT - 1, row.selected() ? HIGHLIGHT : HOVER);
        p.medallion(row.icon(), x, y + 1, 20);
        int valueWidth = p.width(row.value()), color = row.selected() ? RED : INK;
        String title = p.fit(row.title(), this.pageWidth - 30 - valueWidth);
        boolean two = !row.detail().isEmpty();
        p.text(title, x + 25, y + (two ? 2 : 7), color);
        if (two) p.text(p.fit(row.detail(), this.pageWidth - 28), x + 25, y + 12, SOFT);
        else if (valueWidth > 0) p.leader(x + 28 + p.width(title), end - valueWidth - 3, y + 13);
        p.text(row.value(), end - valueWidth, y + (two ? 2 : 7), row.valueColor());
        p.click(x - 3, y, this.pageWidth + 6, ROW_HEIGHT - 1, row.open());
    }

    private void drawFooter(BookPainter p, int foot, List<Setting> fixes) {
        p.rect(this.left, foot + 1, this.pageWidth, 1, LINE);
        int end = this.left + this.pageWidth;
        if (this.edits.isEmpty()) {
            p.text(ui("saved"), this.left, foot + 6, SOFT);
            if (this.chapter == null && fixes.stream().anyMatch(setting -> !locked(setting))) {
                String reset = ui("reset_all");
                p.link(reset, end - p.width(reset), foot + 6, SOFT, () -> fixes.forEach(setting -> edit(setting, setting.defaultValue())));
            }
            return;
        }
        String save = ui("save", this.edits.size()), cancel = ui(this.pageWidth < 200 ? "cancel" : "cancel_all");
        boolean hover = p.over(this.left, foot + 3, p.width(save) + 20, 16);
        p.icon(QUILL, this.left, foot + 2, 1);
        p.text(save, this.left + 19, foot + 6, hover ? RED : INK);
        p.click(this.left, foot + 3, p.width(save) + 20, 16, this::save);
        p.link(cancel, end - p.width(cancel), foot + 6, SOFT, this.edits::clear);
    }

    private void drawArrows(BookPainter p, int x, int y, int page, int pages, IntConsumer open) {
        if (pages < 2) return;
        p.centered((page + 1) + " / " + pages, x + this.pageWidth / 2, y + 3, SOFT);
        if (page > 0) p.arrow(x, y, false, () -> flip(() -> open.accept(page - 1)));
        if (page < pages - 1) p.arrow(x + this.pageWidth - ARROW_WIDTH, y, true, () -> flip(() -> open.accept(page + 1)));
    }

    // ── Page de droite ──────────────────────────────────────────────────────────────────

    /** Médaillon, nom et description ; rend la hauteur où commence la suite. */
    private int drawHead(BookPainter p, Page page) {
        p.medallion(page.icon(), this.right, this.top - 2, 40);
        p.text(page.title().getString(), this.right + 47, this.top + 1, RED);
        int lines = p.paragraph(page.description().getString(), this.right + 47, this.top + 12, this.pageWidth - 48, SOFT);
        int end = this.top + Math.max(43, 15 + lines * 10);
        p.rect(this.right, end, this.pageWidth, 1, LINE);
        return end + 8;
    }

    private void drawPage(BookPainter p, Chapter chapter, Page page) {
        int start = drawHead(p, page);
        List<Setting> settings = page.settings();
        if (settings.isEmpty()) {
            this.rightPages = 1;
            p.paragraph(ui("no_setting"), this.right, start, this.pageWidth, SOFT);
            return;
        }
        if (ModConfig.isRemote()) {
            boolean locked = locked(settings.getFirst());
            String text = ui(locked ? "remote.server" : "remote.display");
            int height = p.lines(text, this.pageWidth - 8).size() * 10 + 4;
            p.rect(this.right, start, this.pageWidth, height, HIGHLIGHT);
            p.paragraph(text, this.right + 4, start + 3, this.pageWidth - 8, locked ? RED : INK);
            start += height + 5;
        }

        boolean restart = settings.stream().anyMatch(Setting::needsRestart);
        List<Setting> table = page.summary() ? List.of()
                : settings.stream().filter(setting -> setting.perLevel() != null && settings.contains(setting.perLevel())).limit(3).toList();
        int tableHeight = table.isEmpty() ? 0 : 22 + table.size() * levelRow(p, table);
        int end = this.bottom - (restart ? 14 : 0);

        // D'abord sur une seule page ; sinon on garde la place des flèches.
        List<List<Item>> pages = flow(p, page, start, end - tableHeight);
        boolean tableAlone = false;
        if (pages.size() > 1) {
            end -= 16;
            pages = flow(p, page, start, end);
            int last = start + pages.getLast().stream().mapToInt(item -> height(p, item)).sum();
            tableAlone = tableHeight > 0 && last + tableHeight > end;
        }
        this.rightPages = pages.size() + (tableAlone ? 1 : 0);
        if (this.wanted != null) {
            for (int i = 0; i < pages.size(); i++)
                if (pages.get(i).stream().anyMatch(item -> item.setting() == this.wanted
                        && (this.openBlock == null || item.setting().choice() != Choice.BLOCK || hasOpenBlock(item)))) {
                    this.rightPage = i;
                    break;
                }
            this.wanted = null;
        }
        this.rightPage = Math.clamp(this.rightPage, 0, this.rightPages - 1);

        int y = start;
        if (this.rightPage < pages.size())
            for (Item item : pages.get(this.rightPage)) {
                drawSetting(p, item, y);
                y += height(p, item);
            }
        if (!table.isEmpty() && this.rightPage == this.rightPages - 1) drawLevels(p, table, y);
        boolean marked = this.rightPage < pages.size() && pages.get(this.rightPage).stream().anyMatch(item -> item.setting().needsRestart());
        if (marked) p.text("* " + ui("restart"), this.right, this.bottom - (this.rightPages > 1 ? 28 : 10), RED);
        drawArrows(p, this.right, this.bottom - 14, this.rightPage, this.rightPages, next -> this.rightPage = next);
    }

    private List<List<Item>> flow(BookPainter p, Page page, int start, int end) {
        List<List<Item>> pages = new ArrayList<>(List.of(new ArrayList<>()));
        int y = start;
        for (Setting setting : page.settings())
            for (Item item : items(p, page, setting, end - start)) {
                int height = height(p, item);
                if (y + height > end && !pages.getLast().isEmpty()) {
                    pages.add(new ArrayList<>());
                    y = start;
                }
                pages.getLast().add(item);
                y += height;
            }
        return pages;
    }

    private List<Item> items(BookPainter p, Page page, Setting setting, int room) {
        Page home = ConfigCatalog.homes().get(setting).page();
        String label = page.summary() && home != page && home.theme() != null ? home.title().getString() : SettingText.label(setting);
        if (setting.unit() != Unit.LIST) return List.of(new Item(setting, label, List.of(), true, true));

        List<List<String>> rows = new ArrayList<>(List.of(new ArrayList<>()));
        int x = 0;
        for (Object entry : (List<?>) value(setting)) {
            int width = setting.choice() == Choice.BLOCK ? this.pageWidth : chipWidth(p, setting, (String) entry);
            if (x > 0 && x + width > this.pageWidth) {
                rows.add(new ArrayList<>());
                x = 0;
            }
            rows.getLast().add((String) entry);
            x += width + 3;
        }
        // Une liste plus haute que la page continue sur la suivante.
        List<Item> items = new ArrayList<>();
        int done = 0;
        while (done < rows.size()) {
            int head = height(p, new Item(setting, label, List.of(), done == 0, true));
            int count = Math.clamp((room - head) / CHIP_HEIGHT, 1, rows.size() - done);
            items.add(new Item(setting, label, rows.subList(done, done + count), done == 0, done + count == rows.size()));
            done += count;
        }
        return items;
    }

    /** Nom lisible d'une ligne, si on en connaît un. */
    private static String entryName(Setting setting, String entry) {
        return setting.choice() == null ? entry : ConfigChoices.name(setting.choice(), entry);
    }

    private int chipWidth(BookPainter p, Setting setting, String entry) {
        return Math.min(this.pageWidth, p.width(entryName(setting, entry)) + 16);
    }

    private static @Nullable String note(Setting setting) {
        String key = setting.key() + ".desc";
        return Language.getInstance().has(key) ? I18n.get(key) : null;
    }

    private int labelWidth(BookPainter p, Setting setting) {
        return switch (setting.unit()) {
            case LIST -> this.pageWidth - 10;
            case SWITCH -> this.pageWidth - 22;
            case COLOR -> this.pageWidth - 84;
            case ONE_OF -> optionBelow(p, setting) ? this.pageWidth : this.pageWidth - optionWidth(p, setting) - 8;
            default -> {
                int value = p.width(SettingText.format(setting, value(setting)));
                if (changed(setting)) value += p.width(SettingText.format(setting, setting.defaultValue())) + 8;
                yield this.pageWidth - Math.max(value, setting == this.editing ? 90 : 0) - 8;
            }
        };
    }

    private int height(BookPainter p, Item item) {
        Setting setting = item.setting();
        int label = p.lines(item.label(), labelWidth(p, setting)).size() * 10;
        return switch (setting.unit()) {
            case LIST -> {
                String note = note(setting);
                int height = item.chips().size() * CHIP_HEIGHT + 10;
                if (hasOpenBlock(item)) height += COLOR_SLIDERS_HEIGHT;
                if (item.first()) height += label + (note == null ? 0 : p.lines(note, this.pageWidth).size() * 10);
                yield item.last() && !locked(setting) ? height + CHIP_HEIGHT : height;
            }
            case SWITCH -> Math.max(16, label + 6);
            case ONE_OF -> optionBelow(p, setting) ? label + 17 : 16;
            case COLOR -> Math.max(16, label + 6) + (setting == this.openColor ? COLOR_SLIDERS_HEIGHT : 0);
            default -> label + 17;
        };
    }

    private boolean hasOpenBlock(Item item) {
        return item.setting().choice() == Choice.BLOCK && item.chips().stream().anyMatch(row -> row.contains(this.openBlock));
    }

    private void drawSetting(BookPainter p, Item item, int y) {
        Setting setting = item.setting();
        boolean locked = locked(setting), changed = changed(setting);
        int color = locked ? SOFT : changed ? RED : INK;
        if (item.first()) {
            List<FormattedCharSequence> lines = p.lines(item.label(), labelWidth(p, setting));
            for (int i = 0; i < lines.size(); i++) p.text(lines.get(i), this.right, y + i * 10, color);
            if (setting.needsRestart())
                p.text("*", this.right + this.font.width(lines.getLast()) + 1, y + (lines.size() - 1) * 10, RED);
            if (setting.unit() == Unit.LIST) {
                String note = note(setting);
                y += lines.size() * 10;
                if (note != null) y += p.paragraph(note, this.right, y, this.pageWidth, SOFT) * 10;
            } else if (setting.unit().isNumber()) {
                drawValue(p, setting, y);
                drawSlider(p, setting, y + lines.size() * 10);
            }
        }
        switch (setting.unit()) {
            case LIST -> drawList(p, item, y + 4);
            case SWITCH -> drawSwitch(p, setting, y);
            case ONE_OF -> drawOption(p, setting, optionBelow(p, setting) ? y + height(p, item) - 16 : y);
            case COLOR -> drawColor(p, setting, y);
            default -> {}
        }
    }

    /** La valeur ; à sa gauche, la valeur d'origine barrée, sur laquelle un clic la remet. */
    private void drawValue(BookPainter p, Setting setting, int y) {
        int end = this.right + this.pageWidth;
        if (setting == this.editing) {
            drawInput(p, end - 90, y, 90);
            return;
        }
        String text = SettingText.format(setting, value(setting));
        int x = end - p.width(text);
        boolean locked = locked(setting), changed = changed(setting);
        boolean hover = !locked && p.over(x - 2, y - 2, p.width(text) + 4, 12);
        p.text(text, x, y, locked ? SOFT : changed || hover ? RED : INK);
        if (hover) {
            p.rect(x, y + 9, p.width(text) - 1, 1, RED);
            p.tooltip(ui("write"));
        }
        if (!locked) p.click(x - 2, y - 2, p.width(text) + 4, 12, () -> startEditing(setting, text));
        if (changed) drawDefault(p, setting, x - 8, y);
    }

    private void drawDefault(BookPainter p, Setting setting, int end, int y) {
        String text = SettingText.format(setting, setting.defaultValue());
        int width = p.width(text), x = end - width;
        p.text(text, x, y, SOFT);
        p.rect(x - 1, y + 3, width + 1, 1, RED);
        if (locked(setting)) return;
        p.click(x - 2, y - 2, width + 4, 12, () -> edit(setting, setting.defaultValue()));
        if (p.over(x - 2, y - 2, width + 4, 12)) p.tooltip(ui("reset", text));
    }

    private void drawSlider(BookPainter p, Setting setting, int y) {
        int x = this.right, width = this.pageWidth;
        double range = setting.max() - setting.min();
        double position = Math.clamp(((Double) setting.shown(value(setting)) - setting.min()) / range, 0.0, 1.0);
        p.rect(x, y + 3, width, 1, 0xFFA5875C);
        if (locked(setting)) {
            p.rect(x, y + 2, (int) Math.round(width * position), 3, 0xFFB39A74);
            return;
        }
        boolean changed = changed(setting);
        double origin = ((Double) setting.shown(setting.defaultValue()) - setting.min()) / range;
        int originX = x + (int) Math.round((width - 1) * Math.clamp(origin, 0.0, 1.0));
        p.rect(x, y + 2, (int) Math.round(width * position), 3, changed ? RED : 0xFF6B4A2F);
        if (changed) p.rect(originX, y, 1, 7, SOFT);
        int handle = x + (int) Math.round((width - 5) * position);
        p.rect(handle + 1, y - 1, 3, 9, INK);
        p.rect(handle, y, 5, 7, INK);
        p.rect(handle + 1, y + 1, 3, 5, changed ? RED : 0xFF8A6340);
        p.drag(x - 2, y - 3, width + 4, 13, mouse -> {
            // La valeur d'origine attire le curseur : elle ne tombe pas toujours sur un cran.
            boolean snap = origin >= 0 && origin <= 1 && Math.abs(mouse - originX) < 2;
            edit(setting, snap ? setting.defaultValue() : setting.at((mouse - x - 2) / (width - 5)));
        });
    }

    private void drawSwitch(BookPainter p, Setting setting, int y) {
        int x = this.right + this.pageWidth - 13;
        boolean on = (boolean) value(setting);
        drawBox(p, x, y - 2, on, locked(setting));
        if (!locked(setting)) p.click(this.right, y - 3, this.pageWidth, 14, () -> {
            edit(setting, !on);
            play(SoundEvents.UI_BUTTON_CLICK);
        });
    }

    private static final int OPTION_ARROW = 12;

    /** Place du nom le plus long, pour que les flèches ne bougent pas d'un clic à l'autre. */
    private static int optionWidth(BookPainter p, Setting setting) {
        return setting.options().stream().mapToInt(option -> p.width(SettingText.format(setting, option))).max().orElse(0) + 2 * OPTION_ARROW;
    }

    /** Sur une page étroite, le choix passe sous son nom. */
    private boolean optionBelow(BookPainter p, Setting setting) {
        return p.width(SettingText.label(setting)) > this.pageWidth - optionWidth(p, setting) - 8;
    }

    /** Un nom entre deux flèches. */
    private void drawOption(BookPainter p, Setting setting, int y) {
        List<Object> options = setting.options();
        int index = options.indexOf(value(setting)), width = optionWidth(p, setting), x = this.right + this.pageWidth - width;
        boolean locked = locked(setting), changed = changed(setting);
        p.centered(SettingText.format(setting, value(setting)), x + width / 2, y, locked ? SOFT : changed ? RED : INK);
        if (locked) return;
        for (int step : new int[]{-1, 1}) {
            int arrow = step < 0 ? x : x + width - p.width(">");
            p.link(step < 0 ? "<" : ">", arrow, y, SOFT, () -> {
                edit(setting, options.get(Math.floorMod(index + step, options.size())));
                play(SoundEvents.UI_BUTTON_CLICK);
            });
        }
        if (!changed) return;
        String origin = SettingText.format(setting, setting.defaultValue());
        p.click(x + OPTION_ARROW, y - 2, width - 2 * OPTION_ARROW, 12, () -> edit(setting, setting.defaultValue()));
        if (p.over(x + OPTION_ARROW, y - 2, width - 2 * OPTION_ARROW, 12)) p.tooltip(ui("reset", origin));
    }

    private void drawBox(BookPainter p, int x, int y, boolean on, boolean locked) {
        p.frame(x, y, 12, 12, locked ? SOFT : INK);
        if (!on) return;
        int color = locked ? SOFT : RED;
        for (int i = 0; i < 3; i++) p.rect(x + 3 + i, y + 5 + i, 2, 2, color);
        for (int i = 0; i < 5; i++) p.rect(x + 5 + i, y + 7 - i, 2, 2, color);
    }

    private void drawColor(BookPainter p, Setting setting, int y) {
        int end = this.right + this.pageWidth, rgb = (int) number(setting);
        p.rect(end - 24, y - 2, 24, 12, INK);
        p.rect(end - 23, y - 1, 22, 10, 0xFF000000 | rgb);
        p.click(end - 24, y - 2, 24, 12, () -> {
            this.openColor = this.openColor == setting ? null : setting;
            this.wanted = this.openColor;
            readColor(rgb);
        });
        if (p.over(end - 24, y - 2, 24, 12)) p.tooltip(ui("color"));

        if (setting == this.editing) {
            drawInput(p, end - 84, y, 56);
        } else {
            String text = SettingText.format(setting, value(setting));
            int x = end - 30 - p.width(text);
            p.link(text, x, y, SOFT, () -> startEditing(setting, text));
            if (changed(setting)) {
                p.click(x - 14, y - 2, 12, 12, () -> {
                    edit(setting, setting.defaultValue());
                    readColor((int) number(setting));
                });
                p.rect(x - 12, y - 1, 8, 10, INK);
                p.rect(x - 11, y, 6, 8, 0xFF000000 | ((Double) setting.defaultValue()).intValue());
                p.rect(x - 13, y + 3, 10, 1, RED);
                if (p.over(x - 14, y - 2, 12, 12)) p.tooltip(ui("reset", SettingText.format(setting, setting.defaultValue())));
            }
        }
        if (setting != this.openColor) return;
        int sliders = y + height(p, new Item(setting, SettingText.label(setting), List.of(), true, true)) - COLOR_SLIDERS_HEIGHT;
        for (int part = 0; part < 3; part++)
            drawColorSlider(p, part, sliders + part * 12, color -> edit(setting, (double) color));
    }

    /** Teinte, vivacité, clarté : chaque bande montre la couleur qu'on obtiendrait. */
    private void drawColorSlider(BookPainter p, int part, int y, IntConsumer choose) {
        int x = this.right, width = this.pageWidth;
        for (int dx = 0; dx < width; dx += 4) {
            float[] shown = this.hsb.clone();
            shown[part] = dx / (float) width;
            if (part == 0) shown[1] = Math.max(shown[1], 0.6f);
            p.rect(x + dx, y, Math.min(4, width - dx), 8, 0xFF000000 | Color.HSBtoRGB(shown[0], shown[1], shown[2]));
        }
        int handle = x + Math.round((width - 3) * this.hsb[part]);
        p.rect(handle, y - 1, 3, 10, INK);
        p.rect(handle + 1, y, 1, 8, 0xFFFFFFFF);
        p.drag(x - 2, y - 2, width + 4, 12, mouse -> {
            this.hsb[part] = (float) Math.clamp((mouse - x - 1) / (width - 3), 0.0, 1.0);
            // Un gris n'a pas de teinte : en choisir une doit se voir.
            if (part == 0 && this.hsb[1] < 0.05f) this.hsb[1] = 0.6f;
            choose.accept(Color.HSBtoRGB(this.hsb[0], this.hsb[1], this.hsb[2]) & 0xFFFFFF);
        });
    }

    private void readColor(int rgb) {
        Color.RGBtoHSB(rgb >> 16 & 0xFF, rgb >> 8 & 0xFF, rgb & 0xFF, this.hsb);
    }

    private void drawList(BookPainter p, Item item, int y) {
        Setting setting = item.setting();
        boolean locked = locked(setting);
        for (List<String> row : item.chips()) {
            if (setting.choice() == Choice.BLOCK) {
                for (String entry : row) y += drawBlock(p, setting, entry, y);
                continue;
            }
            int x = this.right;
            for (String entry : row) {
                int width = chipWidth(p, setting, entry);
                String name = entryName(setting, entry);
                boolean hover = !locked && p.over(x, y, width, 12);
                p.rect(x, y, width, 12, hover ? 0xFFE6CF9F : HIGHLIGHT);
                p.text(p.fit(name, width - 14), x + 4, y + 2, locked ? SOFT : INK);
                if (!locked) {
                    p.text("x", x + width - 9, y + 2, hover ? RED : SOFT);
                    p.click(x, y, width, 12, () -> changeEntries(setting, entries -> entries.remove(entry)));
                    if (hover) p.tooltip(ui("list.remove", name));
                }
                x += width + 3;
            }
            y += CHIP_HEIGHT;
        }
        if (!item.last() || locked) return;
        if (setting == this.editing && this.editingBlock == null) {
            drawInput(p, this.right, y + 2, this.pageWidth);
            return;
        }
        p.link(ui("list.add"), this.right + 4, y + 2, RED, () -> {
            if (setting.choice() == null) startEditing(setting, "");
            else openPicker(setting);
        });
        if (changed(setting)) {
            String reset = ui("list.reset");
            p.link(reset, this.right + this.pageWidth - p.width(reset), y + 2, SOFT, () -> edit(setting, setting.defaultValue()));
        }
    }

    @SuppressWarnings("unchecked")
    private List<String> entries(Setting setting) {
        return (List<String>) value(setting);
    }

    /** L'ordre ne compte pas : une liste revenue à son contenu d'origine n'est plus une correction. */
    private void changeEntries(Setting setting, Consumer<List<String>> change) {
        List<String> entries = new ArrayList<>(entries(setting));
        change.accept(entries);
        List<?> origin = (List<?>) setting.defaultValue();
        edit(setting, entries.size() == origin.size() && entries.containsAll(origin) ? origin : entries);
    }

    /** Couleur, nom, code et croix ; rend la hauteur prise, plus grande quand la couleur est ouverte. */
    private int drawBlock(BookPainter p, Setting setting, String entry, int y) {
        int end = this.right + this.pageWidth, color = OreBlocks.color(entry);
        String block = OreBlocks.name(entry), code = String.format(Locale.ROOT, "#%06X", color);
        boolean locked = locked(setting), open = entry.equals(this.openBlock);
        p.rect(this.right, y, 18, 12, INK);
        p.rect(this.right + 1, y + 1, 16, 10, 0xFF000000 | color);

        boolean writing = setting == this.editing && block.equals(this.editingBlock);
        int codeX = end - 14 - p.width(code);
        p.text(p.fit(entryName(setting, entry), (writing ? end - 70 : codeX) - this.right - 28), this.right + 23, y + 2, locked ? SOFT : INK);
        if (locked) {
            p.text(code, codeX, y + 2, SOFT);
            return CHIP_HEIGHT;
        }
        p.click(this.right, y, 18, 12, () -> {
            this.openBlock = open ? null : entry;
            // La liste s'allonge et peut passer à la page suivante : le livre la suit.
            if (!open) this.wanted = setting;
            readColor(color);
        });
        if (p.over(this.right, y, 18, 12)) p.tooltip(ui("color"));
        if (writing) drawInput(p, end - 70, y + 2, 56);
        else p.link(code, codeX, y + 2, SOFT, () -> {
            startEditing(setting, code);
            this.editingBlock = block;
        });
        p.link("x", end - 8, y + 2, SOFT, () -> changeEntries(setting, entries -> entries.remove(entry)));
        if (p.over(end - 10, y, 10, 12)) p.tooltip(ui("list.remove", entryName(setting, entry)));
        if (!open) return CHIP_HEIGHT;
        for (int part = 0; part < 3; part++)
            drawColorSlider(p, part, y + 18 + part * 12, chosen -> paintBlock(setting, block, chosen));
        return CHIP_HEIGHT + COLOR_SLIDERS_HEIGHT;
    }

    private void paintBlock(Setting setting, String block, int color) {
        String painted = OreBlocks.line(block, color);
        changeEntries(setting, entries -> entries.replaceAll(entry -> OreBlocks.name(entry).equals(block) ? painted : entry));
        if (this.openBlock != null && OreBlocks.name(this.openBlock).equals(block)) this.openBlock = painted;
    }

    // ── Liste à cocher ──────────────────────────────────────────────────────────────────

    /** Ce qui est déjà coché vient d'abord, puis tout par ordre alphabétique. */
    private void openPicker(Setting setting) {
        List<String> entries = entries(setting);
        this.options = ConfigChoices.options(setting.choice()).stream()
                .sorted(Comparator.comparing((Option option) -> !isPicked(setting, entries, option)).thenComparing(option -> plain(option.name())))
                .toList();
        flip(() -> {
            this.picking = setting;
            this.pickPage = 0;
        });
        this.filter.setValue("");
        this.filter.setVisible(true);
        setFocused(this.filter);
    }

    private void closePicker() {
        if (this.picking == null) return;
        this.picking = null;
        this.options = List.of();
        this.filter.setVisible(false);
        if (getFocused() == this.filter) setFocused(null);
    }

    private static boolean isPicked(Setting setting, List<String> entries, Option option) {
        return entries.stream().anyMatch(entry -> ConfigChoices.same(setting.choice(), entry, option.entry()));
    }

    private void pick(Setting setting, Option option) {
        changeEntries(setting, entries -> {
            if (entries.removeIf(entry -> ConfigChoices.same(setting.choice(), entry, option.entry()))) return;
            // Un élément d'origine reprend l'écriture qu'il avait.
            entries.add(((List<?>) setting.defaultValue()).stream().map(String.class::cast)
                    .filter(entry -> ConfigChoices.same(setting.choice(), entry, option.entry())).findFirst().orElse(option.entry()));
        });
        play(SoundEvents.UI_BUTTON_CLICK);
    }

    private void drawPicker(BookPainter p, Setting setting) {
        int end = this.right + this.pageWidth;
        String back = ui("pick.back");
        p.text(p.fit(SettingText.label(setting), this.pageWidth - p.width(back) - 10), this.right, this.top, RED);
        p.link(back, end - p.width(back), this.top, SOFT, () -> turnTo(() -> {}));

        this.filter.setX(this.right + 2);
        this.filter.setY(this.top + 17);
        this.filter.setWidth(this.pageWidth - 4);
        this.filter.extractRenderState(p.graphics);
        if (this.filter.getValue().isEmpty() && !this.filter.isFocused()) p.text(ui("search"), this.right + 2, this.top + 17, 0xFFA08A6C);
        p.rect(this.right, this.top + 27, this.pageWidth, 1, this.filter.isFocused() ? RED : LINE);

        String query = plain(this.filter.getValue().strip());
        List<Option> found = this.options.stream()
                .filter(option -> plain(option.name()).contains(query) || option.entry().contains(query)).toList();
        int y = this.top + 33;
        if (found.isEmpty()) p.paragraph(ui("search.nothing"), this.right, y + 2, this.pageWidth, SOFT);
        int perPage = Math.max(1, (this.bottom - 18 - y) / PICK_HEIGHT);
        this.pickPages = Math.max(1, Math.ceilDiv(found.size(), perPage));
        this.pickPage = Math.clamp(this.pickPage, 0, this.pickPages - 1);
        List<String> entries = entries(setting);
        int first = this.pickPage * perPage;
        for (Option option : found.subList(first, Math.min(found.size(), first + perPage))) {
            boolean picked = isPicked(setting, entries, option);
            if (p.over(this.right - 3, y, this.pageWidth + 6, PICK_HEIGHT)) p.rect(this.right - 3, y, this.pageWidth + 6, PICK_HEIGHT, HOVER);
            if (option.icon() != null) p.medallion(option.icon(), this.right, y, 18);
            else {
                p.rect(this.right, y + 1, 18, 16, INK);
                p.rect(this.right + 1, y + 2, 16, 14, 0xFF000000 | option.color());
            }
            p.text(p.fit(option.name(), this.pageWidth - 42), this.right + 23, y + 5, picked ? RED : INK);
            drawBox(p, end - 13, y + 3, picked, false);
            p.click(this.right - 3, y, this.pageWidth + 6, PICK_HEIGHT, () -> pick(setting, option));
            y += PICK_HEIGHT;
        }
        drawArrows(p, this.right, this.bottom - 14, this.pickPage, this.pickPages, page -> this.pickPage = page);
    }

    private void drawInput(BookPainter p, int x, int y, int width) {
        p.rect(x, y - 2, width, 12, HIGHLIGHT);
        p.rect(x, y + 10, width, 1, RED);
        this.input.setX(x + 3);
        this.input.setY(y);
        this.input.setWidth(width - 6);
        this.input.extractRenderState(p.graphics);
    }

    /** Ce que donnent les réglages à chaque niveau de l'effet, avec autant de colonnes que la page en contient. */
    private void drawLevels(BookPainter p, List<Setting> table, int y) {
        int row = levelRow(p, table);
        int valueY = y + 8 + row;
        int labelWidth = Math.max(p.width(ui("level")), row > LEVEL_ROW ? 0 : longestLabel(p, table)) + 6;
        int widest = 0;
        for (Setting setting : table)
            for (int level = 0; level < LEVELS.length; level++) widest = Math.max(widest, p.width(atLevel(setting, level)));
        int columns = Math.clamp((this.pageWidth - labelWidth) / (widest + 4), 1, LEVELS.length);
        int columnWidth = (this.pageWidth - labelWidth) / columns;

        p.rect(this.right, y + 3, this.pageWidth, 1, LINE);
        p.text(ui("level"), this.right, y + 8, SOFT);
        for (int level = 0; level < columns; level++) {
            int center = this.right + labelWidth + columnWidth * level + columnWidth / 2;
            p.centered(LEVELS[level], center, y + 8, RED);
            for (int i = 0; i < table.size(); i++) p.centered(atLevel(table.get(i), level), center, valueY + i * row, INK);
        }
        for (int i = 0; i < table.size(); i++)
            p.text(p.fit(SettingText.label(table.get(i)), this.pageWidth), this.right, y + 8 + LEVEL_ROW + i * row, INK);
    }

    private static int longestLabel(BookPainter p, List<Setting> table) {
        return table.stream().mapToInt(setting -> p.width(SettingText.label(setting))).max().orElse(0);
    }

    /** Hauteur d'une ligne du tableau : le double quand un nom trop long passe au-dessus de ses valeurs. */
    private int levelRow(BookPainter p, List<Setting> table) {
        return longestLabel(p, table) > this.pageWidth * 2 / 5 ? 2 * LEVEL_ROW : LEVEL_ROW;
    }

    private String atLevel(Setting setting, int level) {
        return SettingText.shortFormat(setting, number(setting) + level * number(setting.perLevel()));
    }

    private @Nullable Setting shownFix(List<Setting> fixes) {
        return fixes.contains(this.shownFix) ? this.shownFix : fixes.isEmpty() ? null : fixes.getFirst();
    }

    private void drawFix(BookPainter p, List<Setting> fixes) {
        this.rightPages = 1;
        Setting setting = shownFix(fixes);
        if (setting == null) return;
        Home home = ConfigCatalog.homes().get(setting);
        int y = drawHead(p, home.page());
        Item item = items(p, home.page(), setting, this.bottom - y - 20).getFirst();
        drawSetting(p, item, y);
        p.link(ui("fixes.open"), this.right, y + height(p, item) + 6, SOFT, () -> jumpTo(home.chapter(), home.page(), setting));
    }

    private void drawLeaving(BookPainter p) {
        this.rightPages = 1;
        p.text(ui("leave.title"), this.right, this.top + 1, RED);
        int y = this.top + 16 + p.paragraph(ui("leave.text", this.edits.size()), this.right, this.top + 16, this.pageWidth, INK) * 10 + 8;
        p.link(ui("leave.save"), this.right, y, INK, () -> {
            save();
            onClose();
        });
        p.link(ui("leave.forget"), this.right, y + 16, INK, () -> {
            this.edits.clear();
            onClose();
        });
        p.link(ui("leave.stay"), this.right, y + 32, INK, () -> this.leaving = false);
    }

    // ── Saisie ──────────────────────────────────────────────────────────────────────────

    private void startEditing(Setting setting, String text) {
        this.editing = setting;
        this.input.setVisible(true);
        this.input.setValue(text);
        this.input.moveCursorToEnd(false);
        this.input.setHighlightPos(0);
        setFocused(this.input);
    }

    private void stopEditing(boolean keep) {
        Setting setting = this.editing;
        if (setting == null) return;
        String block = this.editingBlock;
        this.editing = null;
        this.editingBlock = null;
        this.input.setVisible(false);
        setFocused(null);
        String text = this.input.getValue().strip();
        if (!keep || text.isEmpty()) return;
        if (block != null) {
            String code = text.replace("#", "");
            if (!code.matches("[0-9a-fA-F]{6}")) return;
            paintBlock(setting, block, Integer.parseInt(code, 16));
            readColor(Integer.parseInt(code, 16));
            return;
        }
        if (setting.unit() == Unit.LIST) {
            changeEntries(setting, entries -> {
                if (!entries.contains(text)) entries.add(text);
            });
            return;
        }
        // Texte laissé tel quel : il est arrondi, on ne touche pas à la valeur exacte.
        if (text.equals(SettingText.format(setting, value(setting)))) return;
        Object value = SettingText.parse(setting, text);
        if (value == null) return;
        edit(setting, value);
        if (setting == this.openColor) readColor((int) number(setting));
    }

    @Override
    public boolean mouseClicked(@NonNull MouseButtonEvent event, boolean doubleClick) {
        if (this.editing != null) {
            if (this.input.isMouseOver(event.x(), event.y())) return super.mouseClicked(event, doubleClick);
            stopEditing(true);
        }
        if (this.search.isMouseOver(event.x(), event.y())) {
            setFocused(this.search);
            return super.mouseClicked(event, doubleClick);
        }
        if (this.picking != null && !this.leaving && this.filter.isMouseOver(event.x(), event.y())) {
            setFocused(this.filter);
            return super.mouseClicked(event, doubleClick);
        }
        // On coche puis on cherche autre chose, sans avoir à recliquer dans le champ.
        setFocused(this.picking != null && !this.leaving ? this.filter : null);
        if (!event.isLeftMouse()) return false;
        for (Spot spot : this.spots.reversed()) {
            if (!spot.contains(event.x(), event.y())) continue;
            if (spot.click() != null) spot.click().run();
            if (spot.drag() != null) {
                this.dragging = spot.drag();
                this.dragging.accept(event.x());
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(@NonNull MouseButtonEvent event, double dx, double dy) {
        if (this.dragging == null) return super.mouseDragged(event, dx, dy);
        this.dragging.accept(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(@NonNull MouseButtonEvent event) {
        this.dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (this.dragging != null || scrollY == 0) return false;
        stopEditing(true);
        int step = scrollY > 0 ? -1 : 1;
        if (mouseX < this.width / 2.0) scroll(step, this.leftPage, this.leftPages, page -> this.leftPage = page);
        else if (this.picking != null) scroll(step, this.pickPage, this.pickPages, page -> this.pickPage = page);
        else scroll(step, this.rightPage, this.rightPages, page -> this.rightPage = page);
        return true;
    }

    private void scroll(int step, int page, int pages, IntConsumer open) {
        int next = Math.clamp(page + step, 0, pages - 1);
        if (next == page) return;
        open.accept(next);
        play(SoundEvents.BOOK_PAGE_TURN);
    }

    @Override
    public boolean keyPressed(@NonNull KeyEvent event) {
        if (this.editing != null) {
            if (event.isEscape()) stopEditing(false);
            else if (event.isConfirmation() || event.isCycleFocus()) stopEditing(true);
            else this.input.keyPressed(event);
            return true;
        }
        if (this.search.isFocused()) {
            if (event.isEscape()) {
                this.search.setValue("");
                setFocused(null);
                return true;
            }
            if (this.search.keyPressed(event)) return true;
        }
        if (this.picking != null && !this.leaving) {
            if (event.isEscape()) {
                turnTo(() -> {});
                return true;
            }
            if (this.filter.isFocused() && this.filter.keyPressed(event)) return true;
        }
        if (event.hasControlDown() && event.shortcutKey() == 'f') {
            setFocused(this.picking != null ? this.filter : this.search);
            return true;
        }
        if (event.hasControlDown() && event.shortcutKey() == 's') {
            if (!this.edits.isEmpty()) save();
            return true;
        }
        return super.keyPressed(event);
    }

    /** Avec des changements pas enregistrés, le livre demande d'abord quoi en faire. */
    @Override
    public void onClose() {
        stopEditing(true);
        if (!this.edits.isEmpty()) this.leaving = !this.leaving;
        else this.minecraft.gui.setScreen(this.parent);
    }
}
