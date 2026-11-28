# PS4 creative selection and prompts — Release 1.0.14

## Authority

The reference is `Nejirus/mcps4` commit
`37e258085773f11599cf0ffe29119926769554b7`. The inspected `eboot.elf` has SHA-256
`1bc106605c15cd23a02bc28c03c36060bf5e4f6a185e709e28c7e5ba45eb3cdb`.
Addresses below refer to that image. LCE's corresponding source was used only
to cross-reference field and function names; PS4 instructions and execution
captures determine the behavior implemented here.

## Full quick-select bar

`UIScene_CreativeMenu`'s click routine at `0xa35ff0` copies a catalogue selection
to the carried item before looking for a destination. Its search at `0xa36890`
checks all nine quick-select slots for a complete matching-stack merge, then
checks for an empty slot. A full bar with no complete merge returns failure
without changing the remembered destination. The click routine does not place
the item automatically after that failure. It keeps the item carried and
moves console focus to the remembered quick-select destination. A subsequent
destination selection places or swaps it and returns to the catalogue.

The previous Java helper incorrectly treated that remembered destination as
an automatic replacement slot. `Ps4CreativeHotbar` now returns no destination
when the search fails. `ConsoleCreativeScreen` retains the carried item until
the player chooses its destination. Matching stacks are checked before empty
cells, including an earlier empty cell. Take creates one item; Take All uses
the item's stack limit. Both preserve the selected item's Java NBT.

Controller focus uses the transformed slot bounds at the selected console UI
size. Mouse input keeps its freely positioned pointer. Minecraft's creative
inventory handler and creative inventory packets perform placement and server
synchronization; the PS4 inventory pointers and networking are not copied.
Reinitialization now detaches the Java listener through its mapped field;
the previous reflected name failed after production obfuscation on resize.

## Contextual footer

The creative override at `0xa36bb0` identifies quick-select section `0x15` and
catalogue section `0x16`. A populated catalogue cell shows Cross **Take**, and
shows Triangle **Take All** only for a stackable item. Empty cells do not show
these actions. Quick-select slots retain their common Take, Place or Swap
action, based on the slot and carried stack. Outside the panel, a carried item
can show Drop or Drop All. Blank space inside the panel does not show Drop.

Square **Clear Quick Select** and Circle **Exit** remain global. Hiding those
two prompts whenever the pointer leaves an item would differ from the PS4
creative override. Triangle on an unstackable catalogue item has no effect.

Action labels are the original English strings selected through PS4's tooltip
enum table at `0xee4b60`, including Take, Take All, Place, Place One, Place All,
Drop, Drop All, Swap, Clear Quick Select and Exit.

## Reproduction and scope

```
python docs/reference-tools/ps4/capture_creative114.py --eboot /reference/eboot.elf --english /reference/english-full.json --project .
```

The capture runs the original search and creative tooltip override with
synthetic slot, item-identity, tag-identity, count and maximum-stack callbacks.
It records 32 destination cases and 24 footer cases in
`src/test/resources/ps4/creative114-native.json`, plus the native enum hashes
and their original English labels. The failure cases also check that the
native routine leaves the remembered destination unchanged. World, renderer,
platform initialization and PS4 networking do not run in this capture.

The Java tests compare those native decisions and exercise Java stack limits,
NBT preservation, contextual quick-select actions and nonmutating failure.
The production-client evidence and its tested display configurations are
recorded separately in `RELEASE-1.0.14-RESULTS.json`.
