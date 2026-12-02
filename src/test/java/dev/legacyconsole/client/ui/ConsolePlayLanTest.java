package dev.legacyconsole.client.ui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.util.ArrayList;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.server.LanServerDetection;
import org.junit.Test;
import static org.junit.Assert.*;
import sun.misc.Unsafe;

public class ConsolePlayLanTest {
    @org.junit.BeforeClass public static void bootstrap() {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
    }

    private static Object get(Object object, String name) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(object);
    }

    private static void set(Object object, String name, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(object, value);
    }

    private static Object call(Object object, String name, Class<?>[] types, Object... args) throws Exception {
        Method method = object.getClass().getDeclaredMethod(name, types);
        method.setAccessible(true);
        return method.invoke(object, args);
    }

    @Test public void lanGamesFollowSavedServersAndSurviveReturningFromChildMenus() throws Exception {
        // Avoid constructing the game renderer. Exercise the real screen, list and row builders.
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        ServerList servers = (ServerList) unsafe.allocateInstance(ServerList.class);
        set(servers, "serverList", new ArrayList<ServerData>());
        ConsolePlayScreen play = new ConsolePlayScreen(null, 2);
        set(play, "servers", servers);
        set(play, "layout", new LcePlayLayout(640, 360, 1080));
        LanServerDetection.LanServerList discovered = new LanServerDetection.LanServerList();
        set(play, "lanList", discovered);
        discovered.addServer("[MOTD]LAN World[/MOTD][AD]25565[/AD]", InetAddress.getByName("127.0.0.1"));
        call(play, "syncLanServers", new Class<?>[0]);

        // Add Server closes discovery. Reopening must retain the original list even when clean.
        play.onGuiClosed();
        servers.add(new ServerData("Saved Server", "example.test:25565", false));
        call(play, "startLan", new Class<?>[0]);
        try {
            assertSame(discovered, get(play, "lanList"));
            assertFalse(discovered.isDirty());
            call(play, "syncLanServers", new Class<?>[0]);
            call(play, "rebuild", new Class<?>[0]);
            assertEquals("Saved Server", call(play, "rowTitle", new Class<?>[]{int.class,int.class}, 1, 0));
            assertEquals("LAN World", call(play, "rowTitle", new Class<?>[]{int.class,int.class}, 1, 1));
            LcePlayNavigation navigation = (LcePlayNavigation) get(play, "navigation");
            assertEquals(2, navigation.count[1]);
            assertTrue(play.buttonList.stream().anyMatch(b -> b.id == LcePlayNavigation.id(1,1)));
            assertTrue(navigation.select(1,1));
            assertEquals("127.0.0.1:25565",
                    ((ServerData) call(play, "server", new Class<?>[]{int.class}, 1)).ip);

            // Later announcements append to the same source, with the saved row still first.
            discovered.addServer("[MOTD]Second LAN World[/MOTD][AD]25566[/AD]", InetAddress.getByName("127.0.0.1"));
            for (int i=0;i<servers.size();i++) servers.get(i).pinged=true;
            play.updateScreen();
            assertEquals(3, navigation.count[1]);
            assertEquals("Second LAN World", call(play, "rowTitle", new Class<?>[]{int.class,int.class}, 1, 2));
            assertEquals("Saved Server", call(play, "rowTitle", new Class<?>[]{int.class,int.class}, 1, 0));
            assertFalse(discovered.isDirty());
        } finally {
            play.onGuiClosed();
        }
    }
}
