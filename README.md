# FX Smart Vault Auto Opener

Client-side Fabric mod project for **Minecraft Java 26.3**.

## What this build currently implements

- Press **P** to open the settings GUI.
- Enter any item registry ID, such as `minecraft:heavy_core`, or hold an item and click **Use Main-Hand Item**.
- Reads the actual synced Vault preview from `VaultBlockEntity#getSharedData().getDisplayItem()`.
- Separately detects Normal and Ominous Vault state.
- When the preview matches the selected target, it sends the ordinary client interaction only if the matching Trial Key is already in the main hand or offhand.
- Normal and Ominous scanning can be toggled separately.
- Auto mode is OFF by default.
- Saves settings in `config/fx-smart-vault-auto-opener.json`.

## Important limitations

- This first source build does **not** move keys around in the inventory. Keep the matching key in your main hand or offhand.
- It does not predict hidden loot or read server-only loot tables. It compares only the preview item actually synchronized to the client.
- Multiplayer servers can reject or restrict automated interactions. Follow the server's rules.
- The source has been prepared against the 26.3 Fabric/Mojang-mapped API surface, but it has **not been compiled or play-tested in this environment**. Build and test it before using it in a world.

## Requirements

- Minecraft Java 26.3
- Fabric Loader 0.20.1 or newer compatible 26.3 build
- Fabric API 0.167.0+26.3
- Java JDK 25
- Gradle 9.6

## Build on Windows

1. Install a JDK 25 and make sure `java -version` reports 25.
2. Install Gradle 9.6, or generate a wrapper in this project with `gradle wrapper --gradle-version 9.6`.
3. Open this folder in VS Code or IntelliJ IDEA.
4. Run:

   ```bat
   gradle build
   ```

5. The mod JAR should appear in:

   ```text
   build\libs\fx-smart-vault-auto-opener-1.0.0.jar
   ```

6. Copy that JAR into your Minecraft instance's `mods` folder along with Fabric API.

## Keybind

`P` opens/closes the GUI. You can change the key in Minecraft's Controls menu.

## Project layout

- `FxSmartVaultAutoOpener.java` — keybind, Vault scanning, preview matching, interaction.
- `VaultOpenerScreen.java` — settings GUI.
- `ModConfig.java` — persistent settings.


## 26.3 input and GUI note

Minecraft 26.3 uses SDL3 input and the `GuiGraphicsExtractor` rendering API. This project uses the 26.3-style `InputConstants.KEY_P` binding and `Minecraft.gui.setScreen(...)` screen routing.
