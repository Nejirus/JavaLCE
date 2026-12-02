# Plastic 1.14.0 validation

- 330 automated tests, zero failures/errors. New tests cover preserving an
  installed pack, cleaning up failed copies and resetting pack label colors.
- Static exporter validation: 1,499 source-traced textures (557 console UI
  textures), supported 1.11 paths, exceptions, animation indices/timing, output
  hashes, bed bounds/opaque mattress/pillow color and sixteen distinct shulker
  shell colors. Native atlas recapture matches all 728 registrations.
- Native menu pass: 132 cases, Forge 13.20.1.2588, OptiFine G5. Profiles are
  1280×720/UI 0, 2560×1440/UI 1, 1440×1080/UI 2, 3840×2160/UI 2,
  3024×1964/UI 1 and 2560×1440/UI 1 with LCE Look 1.1.3.
- Checks cover crafting, personal crafting, banners, fireworks, armor dye,
  enchanting, anvil, beacon, brewing, inventory, effects, descriptions,
  chests, Shulkers, furnace, creative and both trading edges. They check
  missing ingredient models, holder bounds, selector position, conditional
  prompts and GL errors, and retain representative screenshots.
- The bed's two halves are baked in all four directions; the placed translated
  nine-box model and HUD are captured with LCE Look.
- The final production build receives a separate native material pass with
  sixteen placed shulker colors and the red bed. `build-equivalence.json`
  verifies its 504 class files and all 558 selected-pack UI files are identical
  to the 132-case build; only shulker material composition changed afterward.
- Native selection tests activate Plastic through the horizontal selector's
  actual Selection/activate path, compare loaded resource bytes, reset to
  Default, verify palette reset, and reapply Plastic. `restart.json` records a
  subsequent complete client launch with Plastic still selected.

These are Mesa software-rendered checks in a private Forge instance. The test
fixture supplies menu contents and mouse positions; real production renderers,
resource loaders and item models draw the results. Physical Retina displays,
controllers and independent multiplayer clients were not used. A software GLX
initialization failure on one relaunch was resolved by disabling VSync in the
private test instance; it occurred before mod/pack initialization.

The fixtures are evidence, not shipped mod classes. Their paths and private
world names target the test workspace. The final build/pack hashes, original
source/archive mappings and explicit exclusions accompany the release.
