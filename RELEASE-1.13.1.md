# Legacy Console 1.13.1 for Minecraft 1.11.2

Use Forge 13.20.1.2588 and Java 8. Replace the previous Legacy Console JAR.
LCE Look 1.1.3 is unchanged; OptiFine 1.11.2 HD U G5 is not redistributed.
Use the same mod version on clients and a modded server.

- Hides the native keyboard dismount hint when a horse, donkey or mule mount
  packet arrives while the console HUD is enabled. Controller riding prompts
  remain available. Unrelated overlay messages retain their normal behavior.
- Fixes the brightness jump between native level-loading frames and ordinary
  GUI loading frames. Native loading now applies the existing display-gamma
  curve after its framebuffer blit and before its own window swap. Raw GUI
  loading frames use that same curve while the world shader is initializing.
  This keeps the existing gamma option and avoids applying two world curves.
- Keeps the progress-fill texture available while Forge temporarily clears
  resource-pack domains during a resource reload.
- Ports the 1.17.1 message background: gray strips extend to both screen edges
  with the source color and existing opacity/fade. Text wrapping, chat width,
  rich components and click positions retain their native behavior.
- Ports the 1.17.1 multiplayer bed announcements and their original strings.
  A new sleeper sees “You are sleeping in a bed…”; other players see the
  sleeper's name. Unchanged sleepers do not repeat the message. Spectators
  receive announcements without counting toward required sleepers. All-asleep
  transitions and unpublished single-player worlds stay silent. Messages are
  visible while the sleeping screen is open. Native night skipping is retained.

The exact source files and API adaptations are recorded in
MESSAGE-PRESENTATION-1131-REFERENCE.json. See TESTING.md and
docs/validation/1.13.1 for verification and its limits.
