package dev.legacyconsole.joincompat;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetworkManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.handshake.NetworkDispatcher;
import org.apache.logging.log4j.LogManager;

/** Install on the dedicated server, or on the host of a LAN world. */
@Mod(modid = "legacyjoincompat", name = "Legacy Join Compatibility", version = "1.3.25",
    acceptedMinecraftVersions = "[1.11.2]", acceptableRemoteVersions = "*",
    dependencies = "required-after:forge@[13.20.1.2588,);required-after:legacyconsole@[1.6.15,1.9.6],[1.13.2],[1.13.3],[1.13.4],[1.13.5],[1.13.6],[1.13.7],[1.14.0],[1.14.1],[1.14.2],[1.14.3],[1.14.4],[1.14.5],[1.14.6],[1.14.7],[1.15.0],[1.15.1],[1.15.2],[1.15.3],[1.15.4],[1.15.5]")
public final class LegacyJoinCompat {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LogManager.getLogger("LegacyJoinCompat").info(
            "Legacy Console accepts vanilla/Forge clients without Legacy Console; "
            + "their crafting tables use the native workbench. Matching console clients retain console crafting.");
    }

    public static boolean supportsConsole(EntityPlayer player) {
        // The original handler already ignores client-side interactions.
        if (!(player instanceof EntityPlayerMP)) return true;
        EntityPlayerMP remote = (EntityPlayerMP) player;
        if (remote.connection == null) return false;
        NetworkManager manager = remote.connection.netManager;
        if (manager.channel() == null) return false;
        // The host's in-process client has the same loaded Legacy Console classes.
        if (manager.isLocalChannel()) return true;
        // Vanilla dispatchers do not have a mod list; do not call getModList on them.
        if (!Boolean.TRUE.equals(manager.channel().attr(NetworkRegistry.FML_MARKER).get())) return false;
        NetworkDispatcher dispatcher = NetworkDispatcher.get(manager);
        ModContainer console = Loader.instance().getIndexedModList().get("legacyconsole");
        return dispatcher != null && console != null
            && console.getVersion().equals(dispatcher.getModList().get("legacyconsole"));
    }
}
