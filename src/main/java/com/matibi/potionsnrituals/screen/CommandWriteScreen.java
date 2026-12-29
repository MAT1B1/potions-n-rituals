package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.network.ExecuteCommandPayload;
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

        Button executeButton = Button.builder(Component.translatable("screen.potions-n-rituals.command_write.execute"), _ -> this.executeCommand())
                .bounds(centerX - 75, centerY + 54, 150, 20)
                .build();
        this.addRenderableWidget(executeButton);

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
    }

    private void executeCommand() {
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

            if (this.deadly) {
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