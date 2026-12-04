package com.fx.smartvault;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VaultBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public final class FxSmartVaultAutoOpener implements ClientModInitializer {
    public static final ModConfig CONFIG = new ModConfig();
    private static KeyMapping openGuiKey;
    private static final Map<Long, Long> ATTEMPT_COOLDOWNS = new HashMap<>();
    private static long lastScanTick = -1L;
    private static String status = "Waiting for a nearby Vault";
    private static String previewStatus = "No preview detected";

    @Override
    public void onInitializeClient() {
        CONFIG.load();
        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.fx_smart_vault_auto_opener.open_gui",
                InputConstants.KEY_P,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new VaultOpenerScreen());
                } else if (client.gui.screen() instanceof VaultOpenerScreen) {
                    client.gui.setScreen(null);
                }
            }

            if (client.player == null || client.level == null || client.gameMode == null) {
                status = "Waiting for a world";
                return;
            }

            if (!CONFIG.autoEnabled || client.gui.screen() != null) {
                status = CONFIG.autoEnabled ? "Paused while a screen is open" : "Auto mode is OFF";
                return;
            }

            if (client.level.getGameTime() % 5L != 0L || lastScanTick == client.level.getGameTime()) {
                return;
            }
            lastScanTick = client.level.getGameTime();
            scanNearbyVaults(client);
        });
    }

    private static void scanNearbyVaults(Minecraft client) {
        BlockPos playerPos = client.player.blockPosition();
        long now = client.level.getGameTime();
        boolean foundVault = false;

        Iterator<Map.Entry<Long, Long>> it = ATTEMPT_COOLDOWNS.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue() > 200L) it.remove();
        }

        for (BlockPos pos : BlockPos.betweenClosed(
                playerPos.offset(-4, -4, -4),
                playerPos.offset(4, 4, 4))) {
            if (client.player.distanceToSqr(Vec3.atCenterOf(pos)) > 25.0) continue;

            var state = client.level.getBlockState(pos);
            if (!state.is(Blocks.VAULT)) continue;

            foundVault = true;
            BlockEntity blockEntity = client.level.getBlockEntity(pos);
            if (!(blockEntity instanceof VaultBlockEntity vault)) continue;

            ItemStack preview = vault.getSharedData().getDisplayItem();
            if (preview.isEmpty()) continue;

            boolean ominous = state.getValue(VaultBlock.OMINOUS);
            if (ominous && !CONFIG.scanOminous) continue;
            if (!ominous && !CONFIG.scanNormal) continue;

            String previewId = BuiltInRegistries.ITEM.getKey(preview.getItem()).toString();
            previewStatus = (ominous ? "Ominous: " : "Normal: ") + previewId;

            Item target = resolveTargetItem();
            if (target == null || !preview.is(target)) {
                status = "Preview does not match target";
                continue;
            }

            InteractionHand keyHand = findCorrectKeyHand(client, ominous);
            if (keyHand == null) {
                status = "Target matched — hold the matching key in either hand";
                continue;
            }

            long key = pos.asLong();
            Long lastAttempt = ATTEMPT_COOLDOWNS.get(key);
            if (lastAttempt != null && now - lastAttempt < 100L) {
                status = "Target matched — interaction cooldown";
                continue;
            }

            BlockHitResult hit = new BlockHitResult(
                    Vec3.atCenterOf(pos),
                    Direction.UP,
                    pos,
                    false
            );

            client.gameMode.useItemOn(client.player, keyHand, hit);
            ATTEMPT_COOLDOWNS.put(key, now);
            status = "Target matched — interaction sent";
        }

        if (!foundVault) {
            status = "No nearby Vault";
            previewStatus = "No preview detected";
        }
    }

    private static InteractionHand findCorrectKeyHand(Minecraft client, boolean ominous) {
        Item required = ominous ? Items.OMINOUS_TRIAL_KEY : Items.TRIAL_KEY;
        if (client.player.getMainHandItem().is(required)) return InteractionHand.MAIN_HAND;
        if (client.player.getOffhandItem().is(required)) return InteractionHand.OFF_HAND;
        return null;
    }

    public static Item resolveTargetItem() {
        try {
            Identifier id = Identifier.parse(CONFIG.targetItemId);
            if (!BuiltInRegistries.ITEM.containsKey(id)) return null;
            return BuiltInRegistries.ITEM.getValue(id);
        } catch (Exception ignored) {
            return null;
        }
    }

    public static String getStatus() {
        return status;
    }

    public static String getPreviewStatus() {
        return previewStatus;
    }

    public static boolean resolveTargetItemFrom(String id) {
        try {
            Identifier parsed = Identifier.parse(id);
            return BuiltInRegistries.ITEM.containsKey(parsed);
        } catch (Exception ignored) {
            return false;
        }
    }

    public static void setTargetFromMainHand() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.player.getMainHandItem().isEmpty()) return;
        CONFIG.targetItemId = BuiltInRegistries.ITEM.getKey(client.player.getMainHandItem().getItem()).toString();
        CONFIG.save();
    }
}
