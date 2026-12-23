# Changelog

## 0.40.2 — 2026-12-23

### Added
- A dedicated trim settings view with the same player preview style as the main settings screen.
- Preset controls and updated preset artwork in the armor visibility interface.
- Separate options for applying armor visibility settings to skulls and Elytra.

### Improved
- Updated the settings layout, sizing, controls, and preview across supported loaders and Minecraft versions.
- Transparent Elytra and skull armor no longer write to the depth buffer, preventing water from appearing transparent through them.
- Updated translations for the new and revised settings.

### Fixed
- Fixed a Minecraft 26.4/26.4.1 render crash when the OIT pipeline provider receives a null stage, including while rendering head previews.
- Fixed inconsistent trim visibility and opacity behavior between loader builds.

### Compatibility
- Updated Fabric, Quilt, Forge, and NeoForge builds for their supported Minecraft versions from 1.21.1 through 1.21.11 and 26.1 through 26.4.1.
