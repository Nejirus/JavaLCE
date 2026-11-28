# Release 1.0.16

For Minecraft 1.17.1 / Forge. Update Legacy Console and Join Compatibility together.

- Creative catalogue and quick-select icons now use PS4's original rounded
  slot viewport calculation, approximately 73×73 source units, with the
  original PS4 slot holder and highlight artwork.
- Carried icons retain PS4's approximately 72×72 viewport and original cursor
  anchor. Slot and carried icons now share the PS4 reference scale across
  16:9, 4:3, 16:10 and Retina-shaped framebuffers.
- The creative menu uses one layout at every global GUI scale. Increasing
  GUI Scale no longer substitutes different compact icon dimensions. Console
  UI Size scales the whole menu uniformly and fits it above the footer.

The [source audit](PS4-CREATIVE-GEOMETRY-116.md) records the original creative
FUI transforms, native slot routine, captured rectangles and Java renderer
adapters. The creative frame, tabs, search and 1.17.1 catalogue retain their
existing implementation.

Validation: **473 automated tests passed**. Original PS4 catalogue and
quick-select slot arithmetic was executed with its authored cell dimensions.
The Java 17 / Forge **37.1.1** production client with the supplied
**OptiFine 1.17.1 HD U H1** produced **54 captures**, covering all three
Console UI Size stops at 1280×720, 1920×1080, 2560×1440, 3840×2160,
1440×1080, 1440×900 and 3024×1964. Additional pairs cover **LCE Look 2.0.0**
and a large global GUI setting. Native geometry and framebuffer pixel checks
passed in **27 slot/carried pairs**. Full-stack pickup, transformed mouse
placement, stack counts and server inventory synchronization passed in all
27 profiles.

These checks use software rendering and a development input fixture.
Physical controllers and Apple Retina hardware are not tested. Item models,
font and enchantment rendering remain Minecraft 1.17.1 adapters. Full results
are recorded in `RELEASE-1.0.16-RESULTS.json` in the source project. Private
test classes, worlds, the PS4 executable and supplied OptiFine are excluded
from downloads.
