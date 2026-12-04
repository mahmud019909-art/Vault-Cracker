package com.fx.smartvault;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("fx-smart-vault-auto-opener.json");

    public String targetItemId = "minecraft:heavy_core";
    public boolean autoEnabled = false;
    public boolean scanNormal = true;
    public boolean scanOminous = true;

    public void load() {
        if (!Files.exists(file)) {
            save();
            return;
        }
        try {
            JsonObject json = GSON.fromJson(Files.readString(file), JsonObject.class);
            if (json == null) return;
            if (json.has("targetItemId")) targetItemId = json.get("targetItemId").getAsString();
            if (json.has("autoEnabled")) autoEnabled = json.get("autoEnabled").getAsBoolean();
            if (json.has("scanNormal")) scanNormal = json.get("scanNormal").getAsBoolean();
            if (json.has("scanOminous")) scanOminous = json.get("scanOminous").getAsBoolean();
        } catch (Exception ignored) {
            // Keep safe defaults if the config is damaged.
        }
    }

    public void save() {
        try {
            Files.createDirectories(file.getParent());
            JsonObject json = new JsonObject();
            json.addProperty("targetItemId", targetItemId);
            json.addProperty("autoEnabled", autoEnabled);
            json.addProperty("scanNormal", scanNormal);
            json.addProperty("scanOminous", scanOminous);
            Files.writeString(file, GSON.toJson(json));
        } catch (Exception ignored) {
            // Config saving failure must not crash the client.
        }
    }
}
