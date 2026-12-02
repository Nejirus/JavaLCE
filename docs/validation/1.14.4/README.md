# 1.14.4 validation evidence

- `native-render.json`: 150 native Forge/Mesa cases using production menu code.
  Only loading-tip padding changed after this pass; `loading-final.json` checks
  that affected view again with the final production JAR at all five profiles.
- `*-startup.json`, `reselect-plastic.json`: separate JVM boots and real title
  menu Exit actions; selected packs are compared in options.txt, GameSettings
  and the native repository. The Plastic JPEG is read through ResourceManager.
- `native-tip-vector.json`: isolated execution of the original mcps4155 layout
  block, with synthetic widget getters/setters. `native-tip-probe.py` reproduces
  it given the pinned original eboot.bin. No native game startup is invoked.
- `source-measurements.json`: native Host/superflat geometry and independently
  verified Plastic archive Git blob IDs / original JPEG hashes.
- `artifact-checks.json`: tests, pack counts and final native-tested JAR hashes.
- `fixture/Menu144QA.java`: private native test driver; never bundled in either
  release JAR. Host state payloads are synthetic; actual production screens and
  resource-pack selection/render paths run inside an integrated Forge client.

OptiFine G5 and physical controllers were not available. The Alternate Blocks
initializer/reset contract is covered by executable ASM tests. Default and
Plastic skin, viewport, pack reload and restart behavior use native Java 8 /
Forge 13.20.1.2588 with Mesa software OpenGL. Java font metrics remain an
explicit adaptation rather than a claim of console font pixel parity.
