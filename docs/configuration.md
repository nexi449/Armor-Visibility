# Configuration

Open the configuration from the Armor Visibility icon beside **Statistics** in the pause menu, or from the mod's configuration entry in Mod Menu (Fabric/Quilt). NeoForge exposes the same screen through its mod configuration entry. Mod Menu is optional.

The main screen combines the controls with a live player preview. The layout adapts to the window size: on compact screens the preview may be hidden and the preset cards move below the controls. The armor-trim screen also rearranges its preview and controls to fit the available space. Changes are saved automatically when you leave a settings screen; **Done** returns to the previous menu.

The screen follows Minecraft's selected language and is available in English, German, Simplified Chinese, Spanish, Brazilian Portuguese, and Russian.

## Main screen

| Control | What it does |
| --- | --- |
| **Helmet**, **Chestplate**, **Leggings**, **Boots** | Set each armor piece's opacity from 0% (transparent) to 100% (fully visible). The adjacent **Glint** button independently toggles that piece's enchantment glint. |
| **Global Armor** | Enables or disables ArmorVisibility's armor settings globally. |
| **Elytra** | Sets elytra opacity from 0% to 100%. |
| **Elytra Glide** | When enabled, forces elytra opacity to 100% while gliding, overriding the elytra opacity slider during flight. |
| **Offhand** | Adjusts offhand-item opacity in first- and third-person rendering. |
| **Cape** | Toggles cape rendering independently of armor settings. |
| **Player Only** | Limits visibility rules to players; mobs and armor stands remain unchanged. |
| **Apply to Others** | Also applies your visibility rules to other players. When disabled, the rules affect your own player but not other players. |
| **Affect Skulls** | Applies the helmet visibility and opacity settings to player heads and skulls worn by entities. |
| **Trims** | Opens the separate armor-trim settings screen. |

The preview displays your player model while configuring the screen. Offhand opacity also applies to special item renderers that use Minecraft's supplied item buffers. First-person map overlays, textureless special models, and third-party renderers that bypass those buffers may remain fully visible; these cases are not affected by the Fabric implementation either.

## Armor trims

Choose **Trims** on the main screen to open the trim controls. For each armor piece—helmet, chestplate, leggings, and boots—you can:

- Toggle that piece's trim on or off.
- Set trim opacity independently from the armor piece's opacity, from 0% (transparent) to 100% (fully visible).

The trim screen includes a preview of your equipped armor. Join a world to see the player model and its armor in the preview.

## Presets

The five preset cards store the complete configuration: armor and elytra opacity, per-piece enchantment glint, trim visibility and opacity, offhand opacity, and all visibility toggles. **Left-click** an empty card to save the current settings; left-click a saved card to load it. **Right-click** a saved card to delete it. Hover over a card for a summary of its settings.

## Config file

Settings and presets are stored in `config/armorvisibility.json` in the Minecraft game directory. The file is created automatically and updated when you leave a settings screen.
