# Legacy Join Compatibility 1.3.7

An optional server add-on for Minecraft Java 1.11.2 and Forge 13.20.1.2588.
Version 1.3.7 supports **Legacy Console 1.13.2** and the older builds listed in
[REFERENCE.json](REFERENCE.json). Vanilla 1.11.2 clients can join and use native
crafting tables.

## Install

1. Stop the server.
2. Keep `legacy-console-1.11.2-1.13.2.jar` in its `mods` folder.
3. Remove the old Legacy Join Compatibility JAR. Add `legacy-join-compat-1.11.2-1.3.7.jar` to that same server `mods` folder.
4. Restart the server. Friends connect using Minecraft Java **1.11.2**.

Friends do not need this add-on, Legacy Console, or Forge. Clients that use
Legacy Console must use the **same Legacy Console version as the server**.

For a LAN world, install both JARs on the host. The host keeps console crafting.

## Per-player behavior

Players without Legacy Console get their normal Java inventory, crafting-table
screen and controls. Native server crafting consumes the ingredients and grants
the result. Players with matching Legacy Console retain console menus and
Legacy Console's server-validated crafting requests. A server add-on cannot add
console textures, menus or controller support to an unmodified client.

Only Legacy Console's missing-client requirement and its crafting-table
interception are changed. Forge's registry synchronization and other mods'
connection requirements remain active. This does not supply missing blocks,
items or protocols from unrelated content mods.

## How it works

The add-on checks the Legacy Console version and patches two methods at load time.

- `compatible`: accepts a remote **client** when its mod list omits
  `legacyconsole`. Existing version checks still handle clients advertising it.
- `openTable`: allows the original block interaction to proceed for clients
  without console support, so Minecraft opens its normal workbench container.

It uses Forge's established connection type and negotiated mod list to choose
the table behavior per player. Native local channels retain console behavior.
The event is not canceled or replaced for vanilla clients, preserving normal
interaction handling and other mods' event checks.

The transformer verifies the supported Legacy Console version and both target
handlers. An unsupported Legacy Console build produces an explicit startup
error rather than partially applying an unknown patch.

RegSyncFix by ILikeFood971 inspired the goal. Its implementation targets Fabric;
this add-on uses Forge 1.11.2's connection mechanism and does not disable global
registry synchronization. Reference revision:
https://github.com/ILikeFood971/RegSyncFix/tree/db46c760d35ac81d61290c7de6b9efd4fefceacf

## Build from source

Use **Java 8** and the Gradle wrapper from the JavaLCE checkout:

```sh
./gradlew -p join-compat setupCiWorkspace build -x getAssets
```

The distributable is `join-compat/build/libs/legacy-join-compat-1.11.2-1.3.7.jar`.
From the extracted standalone source archive, use Java 8 and run
`gradle setupCiWorkspace build -x getAssets` with Gradle 2.14.
