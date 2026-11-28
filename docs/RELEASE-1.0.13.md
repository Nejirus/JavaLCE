# Release 1.0.13

For Minecraft 1.17.1 / Forge. Update Legacy Console and Join Compatibility together.

- Fixed the compass artwork changing at one angle. Removed the accidental
  single-frame PS4 texture override; the complete Java compass animation now
  uses consistent artwork. Its other frames were not invented or presented as
  a reconstructed PS4 animation.
- Corrected the cartography map-name field's alignment, width and white text,
  using the original PS4 input-field style and the existing Java name handling.
- Added the original PS4 connection message box over the main menu and panorama
  for both disconnections and failed connections. Uses native panel, button,
  headings, labels and one-button reflow. Actual server error text is retained;
  long messages can scroll. Mouse, Enter and controller dismissal return home.
- Corrected trading's missing-material warning marks and unavailable result
  indicator. Sold-out offers use a normal slot and half-opacity icon instead
  of the locked-level frame. Trading retains its PS4 count decorations and
  distinct availability rules.
- Made crafting's Create prompt follow PS4 availability. Item information and
  special-crafting actions follow mouse item context, with selected-item
  context retained for keyboard/controller navigation. Global navigation and
  recipe-filter prompts remain available. Trading's Trade prompt follows the
  same mouse/navigation distinction.

The [reference audit](PS4-MENU-FIXES-113.md) records the mcps4 revision, original
routines, FUI data, native captures and Java integration choices.

Validation: **465 automated tests passed**. The Forge **37.1.1** production
client ran with the supplied **OptiFine 1.17.1 HD U H1**, with shaders off and
**LCE Look 2.0.0**. **74 captures** include cartography, trading and connection
messages at all three console UI sizes across 720p, 1080p, 1440p, 4K, 4:3,
16:10 and 3024×1964 display geometry. Actual inventory-funded trades, trader
level persistence, disconnect reasons, connection failure, long-message
scrolling, crafting focus and all 32 compass-frame resources passed. Pixel
checks passed for white map-name alignment and the presence/absence of native
trading warning marks in 44 captures. Native captures cover 24 footer decisions
and five message-box layouts, including negative half-value rounding.

These are software-rendered client and geometry checks, not physical Apple
Retina hardware or physical-controller certification. Full validation evidence
is in `RELEASE-1.0.13-RESULTS.json` in the source project.
