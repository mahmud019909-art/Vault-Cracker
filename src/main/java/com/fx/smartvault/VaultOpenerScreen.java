package com.fx.smartvault;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class VaultOpenerScreen extends Screen {
    private EditBox itemIdField;

    public VaultOpenerScreen() {
        super(Component.literal("FX Smart Vault Auto Opener"));
    }

    @Override
    protected void init() {
        int panelWidth = 300;
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(24, (this.height - 220) / 2);

        itemIdField = new EditBox(this.font, left + 18, top + 55, panelWidth - 36, 20,
                Component.literal("Target item ID"));
        itemIdField.setMaxLength(120);
        itemIdField.setValue(FxSmartVaultAutoOpener.CONFIG.targetItemId);
        this.addRenderableWidget(itemIdField);

        this.addRenderableWidget(Button.builder(Component.literal("Save Target"), button -> {
            String value = itemIdField.getValue().trim();
            if (value.contains(":") && FxSmartVaultAutoOpener.resolveTargetItemFrom(value)) {
                FxSmartVaultAutoOpener.CONFIG.targetItemId = value;
                FxSmartVaultAutoOpener.CONFIG.save();
            }
        }).bounds(left + 18, top + 82, 126, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Use Main-Hand Item"), button -> {
            FxSmartVaultAutoOpener.setTargetFromMainHand();
            itemIdField.setValue(FxSmartVaultAutoOpener.CONFIG.targetItemId);
        }).bounds(left + 156, top + 82, 126, 20).build());

        this.addRenderableWidget(Button.builder(autoLabel(), button -> {
            FxSmartVaultAutoOpener.CONFIG.autoEnabled = !FxSmartVaultAutoOpener.CONFIG.autoEnabled;
            FxSmartVaultAutoOpener.CONFIG.save();
            button.setMessage(autoLabel());
        }).bounds(left + 18, top + 112, 126, 20).build());

        this.addRenderableWidget(Button.builder(normalLabel(), button -> {
            FxSmartVaultAutoOpener.CONFIG.scanNormal = !FxSmartVaultAutoOpener.CONFIG.scanNormal;
            FxSmartVaultAutoOpener.CONFIG.save();
            button.setMessage(normalLabel());
        }).bounds(left + 156, top + 112, 126, 20).build());

        this.addRenderableWidget(Button.builder(ominousLabel(), button -> {
            FxSmartVaultAutoOpener.CONFIG.scanOminous = !FxSmartVaultAutoOpener.CONFIG.scanOminous;
            FxSmartVaultAutoOpener.CONFIG.save();
            button.setMessage(ominousLabel());
        }).bounds(left + 18, top + 142, 264, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose())
                .bounds(left + 18, top + 172, 264, 20).build());
    }

    private static Component autoLabel() {
        return Component.literal("Auto: " + (FxSmartVaultAutoOpener.CONFIG.autoEnabled ? "ON" : "OFF"));
    }

    private static Component normalLabel() {
        return Component.literal("Normal: " + (FxSmartVaultAutoOpener.CONFIG.scanNormal ? "ON" : "OFF"));
    }

    private static Component ominousLabel() {
        return Component.literal("Ominous: " + (FxSmartVaultAutoOpener.CONFIG.scanOminous ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, this.width, this.height, 0xB0000000);
        int panelWidth = 300;
        int left = (this.width - panelWidth) / 2;
        int top = Math.max(24, (this.height - 220) / 2);
        graphics.fill(left, top, left + panelWidth, top + 220, 0xE91B1F2A);
        graphics.text(this.font, "FX SMART VAULT AUTO OPENER", left + 18, top + 16, 0xFFFFFFFF);
        graphics.text(this.font, "Target item (example: minecraft:heavy_core)", left + 18, top + 42, 0xFFB9C7D8);
        graphics.text(this.font, "Preview: " + FxSmartVaultAutoOpener.getPreviewStatus(), left + 18, top + 198, 0xFFB9C7D8);
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.text(this.font, "Status: " + FxSmartVaultAutoOpener.getStatus(), left + 18, top + 210, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
