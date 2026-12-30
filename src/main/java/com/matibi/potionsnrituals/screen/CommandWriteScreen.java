package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.network.AskQuillPricePayload;
import com.matibi.potionsnrituals.network.ExecuteCommandPayload;
import com.matibi.potionsnrituals.network.QuillPricePayload;
import com.matibi.potionsnrituals.util.AttributeUtils;
import com.matibi.potionsnrituals.util.CommandPricing;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.NonNull;

public class CommandWriteScreen extends Screen {

    private EditBox commandBox;
    private float currentCost = 0.0F;
    /** La vie max ne suffit pas : la commande coûtera la vie. */
    private boolean deadly = false;
    /** Le contenu copié est interdit à la Plume. */
    private boolean refused = false;
    /** Le contenu copié s'ajoutera au prix, sans qu'on sache de combien. */
    private boolean unsure = false;

    /** Attente avant de demander un prix : pas une question par lettre tapée. */
    private static final int TYPING = 6;
    /** Sans réponse au bout de ce temps, on n'attend plus. */
    private static final int PATIENCE = 60;
    /** Ticks depuis la dernière lettre d'une commande dont le vrai prix se demande au serveur, ou -1. */
    private int waiting = -1;
    private Button executeButton;

    /** Au-delà, la rangée sortirait de l'écran. */
    private static final int MAX_HEARTS = 25;
    private static final Identifier FULL_HEART_TEXTURE = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Identifier HALF_HEART_TEXTURE = Identifier.withDefaultNamespace("hud/heart/half");
    private static final Identifier CONTAINER_TEXTURE = Identifier.withDefaultNamespace("hud/heart/container");

    public CommandWriteScreen() {
        super(Component.translatable("screen.potions-n-rituals.command_write.title").withStyle(ChatFormatting.GOLD));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        int titleWidth = this.font.width(this.title);
        int titleX = (this.width - titleWidth) / 2;
        int titleY = centerY - 70;
        this.addRenderableWidget(new StringWidget(titleX, titleY, titleWidth, 9, this.title, this.font));

        this.commandBox = new EditBox(this.font, centerX - 125, centerY - 35, 250, 20, Component.translatable("screen.potions-n-rituals.command_write.placeholder"));
        this.commandBox.setMaxLength(256);
        this.commandBox.setResponder(this::updateCost);
        this.addRenderableWidget(this.commandBox);
        this.setInitialFocus(this.commandBox);

        this.executeButton = Button.builder(Component.translatable("screen.potions-n-rituals.command_write.execute"), _ -> this.executeCommand())
                .bounds(centerX - 75, centerY + 54, 150, 20)
                .build();
        this.addRenderableWidget(this.executeButton);

        Button cancelButton = Button.builder(Component.literal("✕").withStyle(ChatFormatting.RED), _ -> this.onClose())
                .bounds(centerX + 125, titleY - 5, 20, 20)
                .build();
        this.addRenderableWidget(cancelButton);
    }

    private void updateCost(String fullCommand) {
        if (Minecraft.getInstance().player == null) return;

        String cleanCommand = CommandPricing.normalize(fullCommand);

        this.currentCost = 0.0F;
        if (!cleanCommand.isEmpty())
            this.currentCost = CommandPricing.cost(Minecraft.getInstance().player, cleanCommand);
        this.deadly = !AttributeUtils.canLoseHealth(Minecraft.getInstance().player, this.currentCost);
        this.refused = false;
        this.unsure = false;
        this.waiting = CommandPricing.mayCopy(cleanCommand) ? 0 : -1;
        this.executeButton.active = this.waiting < 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.waiting < 0) return;
        this.waiting++;
        if (this.waiting == TYPING) ClientPlayNetworking.send(new AskQuillPricePayload(this.commandBox.getValue()));
        if (this.waiting < PATIENCE) return;
        this.unsure = true;
        this.waiting = -1;
        this.executeButton.active = true;
    }

    /** Le vrai prix, contenu des coffres compris. Une réponse à un texte déjà modifié est ignorée. */
    public void receivePrice(QuillPricePayload price) {
        if (Minecraft.getInstance().player == null || !price.command().equals(this.commandBox.getValue())) return;
        this.waiting = -1;
        this.currentCost = price.cost();
        this.deadly = !AttributeUtils.canLoseHealth(Minecraft.getInstance().player, this.currentCost);
        this.refused = price.refused();
        this.unsure = price.unsure();
        this.executeButton.active = !this.refused;
    }

    private void executeCommand() {
        if (!this.executeButton.active) return;
        String command = this.commandBox.getValue();

        if (!command.isEmpty()) {
            if (command.startsWith("/"))
                command = command.substring(1);

            ClientPlayNetworking.send(new ExecuteCommandPayload(command));
            this.onClose();
        }
    }

    @Override
    public void extractRenderState(@NonNull GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        if (this.currentCost > 0) {
            Component costTitle = Component.translatable("screen.potions-n-rituals.command_write.cost").withStyle(ChatFormatting.GOLD);
            int costTitleWidth = this.font.width(costTitle);
            graphics.text(this.font, costTitle, centerX - (costTitleWidth / 2), centerY - 10, 0xFFAA00FF, true);

            int fullHearts = (int) (this.currentCost / 2);
            boolean hasHalfHeart = (this.currentCost % 2) != 0;
            int totalHearts = fullHearts + (hasHalfHeart ? 1 : 0);
            if (totalHearts > MAX_HEARTS) {
                String heartText = totalHearts + " x ";
                int heartX = centerX - (this.font.width(heartText) + 9) / 2;
                graphics.text(this.font, heartText, heartX, centerY + 3, 0xFFFF5555, true);
                graphics.blitSprite(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, heartX + this.font.width(heartText), centerY + 2, 9, 9);
                graphics.blitSprite(GuiPipeline.TEXTURED, FULL_HEART_TEXTURE, heartX + this.font.width(heartText), centerY + 2, 9, 9);
                fullHearts = 0;
                hasHalfHeart = false;
            }

            int startX = centerX - ((totalHearts * 9) / 2);
            int heartsY = centerY + 2;

            for (int i = 0; i < fullHearts; i++) {
                graphics.blitSprite(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, startX + (i * 9), heartsY, 9, 9);
                graphics.blitSprite(GuiPipeline.TEXTURED, FULL_HEART_TEXTURE, startX + (i * 9), heartsY, 9, 9);
            }

            if (hasHalfHeart) {
                graphics.blitSprite(GuiPipeline.TEXTURED, CONTAINER_TEXTURE, startX + (fullHearts * 9), heartsY, 9, 9);
                graphics.blitSprite(GuiPipeline.TEXTURED, HALF_HEART_TEXTURE, startX + (fullHearts * 9), heartsY, 9, 9);
            }

            int xpPrice = Math.max(0, ModConfig.get().xp_command_price);
            String xpText = xpPrice + " x ";
            int xpTextWidth = this.font.width(xpText);
            int xpY = centerY + 14;
            int totalWidth = xpTextWidth + 16;
            int xpStartX = centerX - (totalWidth / 2);

            graphics.text(this.font, xpText, xpStartX, xpY + 4, 0xFF0BE637, true);
            graphics.item(new ItemStack(Items.EXPERIENCE_BOTTLE), xpStartX + xpTextWidth, xpY);

            if (this.refused || this.unsure && !this.deadly) {
                Component note = Component.translatable("screen.potions-n-rituals.command_write." + (this.refused ? "forbidden" : "unsure"));
                graphics.text(this.font, note, centerX - this.font.width(note) / 2, centerY + 37, this.refused ? 0xFFFF5555 : 0xFFFFAA00, true);
            } else if (this.deadly) {
                Component danger = Component.translatable("screen.potions-n-rituals.command_write.danger");
                int dangerX = centerX - (18 + 4 + this.font.width(danger)) / 2;
                int dangerY = centerY + 32;
                graphics.blitSprite(GuiPipeline.TEXTURED, Hud.getMobEffectSprite(ModEffects.DEATH), dangerX, dangerY, 18, 18);
                graphics.text(this.font, danger, dangerX + 22, dangerY + 5, 0xFFFF5555, true);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}