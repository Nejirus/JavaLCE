# Legacy Console 1.13.0 for Minecraft 1.11.2

Use Forge 13.20.1.2588 and Java 8. Replace the previous Legacy Console JAR.
LCE Look 1.1.3 is unchanged. OptiFine 1.11.2 HD U G5 remains optional and is
not redistributed.

- Keeps the PS4 panorama moving during 1.11.2's blocking server-loading waits.
  Rendering is no longer restricted to the native 200ms polling cadence. The
  original 30fps panorama animation and the 1.17.1 tip shuffle remain unchanged.
- Uses a neutral UI rendering state through the loading framebuffer blit, so
  world fog, lightmap, shader and sRGB state do not darken the panorama.
- Ports horse, donkey and mule riding controls, glyphs and inventory presentation
  from the 1.17.1 build. Cross charges/releases the native jump, Triangle opens
  the riding inventory, and R3 dismounts without leaving crouch toggled on.
- Adds the source horse health and jump widgets without switching HUD size when
  mounting. Saddle, armor and cargo use native 1.11.2 server transactions.
- Ports the 1.17.1 HUD layout and scaling safeguards, wither rendering, native-air
  visibility, and PS4 effect tiles. The corrected source controller glyph set is
  included, with stick-click icons aligned to the face-button row.
- Ports selected-item information above the HUD: item/enchantment/attribute
  lines, source colors, 60-tick duration, authored fade and five-line limit.
  Tool wear and stack-count changes do not restart it. Text keeps its source
  size across HUD presets and moves clear of the crosshair when needed.

The three existing HUD size settings remain available. Source rules and
1.11.2 API adaptations are recorded in HUD-RIDING-1130-REFERENCE.json. See
TESTING.md and docs/validation/1.13.0 for verification and hardware limits.
