package com.matibi.potionsnrituals.book;

import com.matibi.potionsnrituals.config.Bans;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class BookStructure {
    private final Component bookTitle;
    private final List<BookPage> flatPages = new ArrayList<>();
    private final Map<String, Integer> anchorToPageIndex = new HashMap<>();

    private final List<Consumer<List<Object>>> rootBuilders = new ArrayList<>();

    private boolean hasAutoSummary = false;
    private String summaryTitle = "book.potions-n-rituals.basic.toc";

    public BookStructure(String bookTitle) {
        this.bookTitle = Component.translatable(bookTitle);
    }

    public BookStructure tableOfContents(String title) {
        this.hasAutoSummary = true;
        this.summaryTitle = title;
        return this;
    }

    public BookStructure page(BookPage page) {
        this.rootBuilders.add(elements -> elements.add(page));
        return this;
    }

    public BookStructure chapter(String title, Consumer<Chapter> configuration) {
        this.rootBuilders.add(elements -> {
            Chapter chapter = new Chapter(title);
            configuration.accept(chapter);
            if (!chapter.isEmpty()) elements.add(chapter);
        });
        return this;
    }

    public BookStructure build() {
        this.flatPages.clear();
        this.anchorToPageIndex.clear();

        List<Object> rootElements = new ArrayList<>();
        if (hasAutoSummary) {
            flatPages.add(new BookPage.EmptyPage());
        }

        for (Consumer<List<Object>> builder : rootBuilders) {
            builder.accept(rootElements);
        }

        for (Object element : rootElements) {
            if (element instanceof Chapter chat) {
                flattenChapter(chat, true);
            } else if (element instanceof BookPage page) {
                int index = flatPages.size();
                flatPages.add(page);
                if (page.id() != null) {
                    anchorToPageIndex.put(page.id(), index);
                }
            }
        }

        // Avant le sommaire, qui ne doit pas trahir le titre d'une page scellée.
        flatPages.replaceAll(page -> seal(page, null));

        if (hasAutoSummary) {
            Component summaryBody = generateSummaryText(rootElements);
            flatPages.set(0, new BookPage.TextPage("summary", Component.translatable(summaryTitle), summaryBody));
        }

        return this;
    }

    /** Selon ce sceau, ou sans lui selon l'id de la page. */
    @Environment(EnvType.CLIENT)
    private static BookPage seal(BookPage page, @Nullable BookCondition seal) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return page;
        return seal == null ? BookSeals.apply(page, player) : BookSeals.apply(page, seal, player);
    }

    private void flattenChapter(Chapter chapter, boolean isRoot) {
        String prefix = isRoot ? "chapter_" : "subchapter_";
        anchorToPageIndex.put(prefix + chapter.title, flatPages.size());

        for (BookPage page : chapter.pages) {
            int index = flatPages.size();
            flatPages.add(chapter.seal == null ? page : seal(page, chapter.seal));
            if (page.id() != null) {
                anchorToPageIndex.put(page.id(), index);
            }
        }
        for (Chapter sub : chapter.subChapters) {
            flattenChapter(sub, false);
        }
    }

    private Component generateSummaryText(List<Object> rootElements) {
        var text = Component.translatable("book.potions-n-rituals.basic.toc2");

        for (Object element : rootElements) {
            if (element instanceof Chapter chat) {
                Integer chatIndex = anchorToPageIndex.get("chapter_" + chat.title);
                if (chatIndex != null) {
                    text.append(linkText("", chat.title, chatIndex, chat.pageCount())
                            .withStyle(ChatFormatting.DARK_RED)
                            .append("\n")
                            .withStyle(s -> s.withClickEvent(new ClickEvent.ChangePage(chatIndex))));
                }

                for (Chapter subChat : chat.subChapters) {
                    Integer subIndex = anchorToPageIndex.get("subchapter_" + subChat.title);
                    if (subIndex != null) {
                        text.append(linkText("- ", subChat.title, subIndex, 1)
                                .withStyle(ChatFormatting.DARK_GRAY)
                                .append("\n")
                                .withStyle(s -> s.withClickEvent(new ClickEvent.ChangePage(subIndex))));
                    }
                }
            }
        }
        return text;
    }

    /** Le titre d'un lien, en runes si les pages qu'il annonce sont toutes scellées : un chapitre entier, ou la page visée d'une partie. */
    private MutableComponent linkText(String prefix, String title, int index, int pages) {
        Component name = Component.translatable(title);
        boolean sealed = flatPages.subList(index, index + pages).stream().allMatch(BookStructure::isSealed);
        return sealed ? Runes.link(flatPages.get(index).id(), prefix, name) : Component.literal(prefix).append(name);
    }

    private static boolean isSealed(BookPage page) {
        return page instanceof BookPage.SealedPage || page instanceof BookPage.SidedPage sided && isSealed(sided.page());
    }

    public Component getBookTitle() { return bookTitle; }
    public List<BookPage> getFlatPages() { return flatPages; }

    public static class Chapter {
        private final String title;
        private final List<BookPage> pages = new ArrayList<>();
        private final List<Chapter> subChapters = new ArrayList<>();
        private boolean lostSubChapter;
        private @Nullable BookCondition seal;

        public Chapter(String title) {
            this.title = title;
        }

        public Chapter page(BookPage page) {
            this.pages.add(page);
            return this;
        }

        /** Ferme toutes les pages de cette partie, mais pas ses sous-parties. */
        public Chapter sealed(BookCondition seal) {
            this.seal = seal;
            return this;
        }

        public Chapter subChapter(String title, Consumer<Chapter> configuration) {
            Chapter sub = new Chapter(title);
            configuration.accept(sub);
            if (sub.isEmpty()) this.lostSubChapter = true;
            else this.subChapters.add(sub);
            return this;
        }

        /** Partie qui disparaît avec l'artefact dont elle parle. */
        public Chapter subChapter(Item artifact, String title, Consumer<Chapter> configuration) {
            return subChapter(title, sub -> {
                if (!Bans.isItemBanned(artifact)) configuration.accept(sub);
            });
        }

        private int pageCount() {
            return this.pages.size() + this.subChapters.stream().mapToInt(Chapter::pageCount).sum();
        }

        /** Tout ce qu'il décrivait est interdit : une illustration seule ne fait pas un chapitre. */
        private boolean isEmpty() {
            return this.subChapters.isEmpty() && (this.lostSubChapter || this.pages.isEmpty());
        }
    }
}