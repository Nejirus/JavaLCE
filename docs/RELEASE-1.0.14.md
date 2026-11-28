# Release 1.0.14

For Minecraft 1.17.1 / Forge. Update Legacy Console and Join Compatibility together.

- Creative-menu Take and Take All prompts now follow the item under the
  pointer. Empty cells and blank space omit those actions; unstackable items
  omit Take All. Quick-select slots show their applicable Take, Place or Swap
  action. PS4's global Clear Quick Select and Exit prompts remain visible.
- Selecting a catalogue item with a full quick-select bar now leaves it
  carried until you choose a destination. It no longer immediately replaces
  the first or previously selected slot. A complete matching-stack merge is
  preferred over an empty slot, following the original PS4 search.
- Single-item and full-stack selections retain their item data and synchronize
  the chosen destination with the server. Controller focus uses the current
  console UI size when moving between the catalogue and quick-select bar.
- Fixed a creative-screen resize crash caused by looking up a Java inventory
  listener with an obsolete reflected field name in the packaged mod.

These changes use mcps4's original click routine, destination search and
creative tooltip override. The [reference audit](PS4-CREATIVE-114.md) records
the source revision, addresses, native captures and Java integration.

Validation: **467 automated tests passed**. Native captures cover **32** PS4
destination searches and **24** creative-footer cases. The Forge **37.1.1**
production client ran with the supplied **OptiFine 1.17.1 HD U H1**, shaders off
and **LCE Look 2.0.0**, producing **52 captures**. All three console UI sizes
were checked at 1280×720, 1920×1080, 2560×1440, 3840×2160, 1440×1080,
1440×900 and 3024×1964. Live checks covered full-bar carrying, explicit slot
selection, merge priority, one-item/full-stack quantities, custom item data,
empty cells and server inventory synchronization. Footer pixel checks passed
in 44 captures.

These are software-rendered client and input-fixture checks; physical
controllers and Apple Retina hardware are not certified. Full results are
recorded in `RELEASE-1.0.14-RESULTS.json` in the source project. The private QA
driver and worlds are excluded from the downloads.
