package dev.legacyconsole.client;

import dev.legacyconsole.CommonProxy;
import dev.legacyconsole.client.input.ConsoleMovement;
import dev.legacyconsole.client.input.ConsoleShield;
import dev.legacyconsole.client.input.ControllerCursor;
import dev.legacyconsole.client.input.ControllerInput;
import dev.legacyconsole.client.ui.*;
import dev.legacyconsole.crafting.ConsoleContainer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.inventory.*;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;
import org.lwjgl.input.Keyboard;

public final class ClientProxy extends CommonProxy {
  @Override
  public boolean isPublished(net.minecraft.server.MinecraftServer server) {
    return server.isDedicatedServer()
        || server instanceof net.minecraft.server.integrated.IntegratedServer
            && ((net.minecraft.server.integrated.IntegratedServer) server).getPublic();
  }

  private final KeyBinding crafting =
      new KeyBinding("key.legacyconsole.crafting", Keyboard.KEY_C, "key.categories.legacyconsole");
  private final KeyBinding settings =
      new KeyBinding("key.legacyconsole.settings", Keyboard.KEY_F8, "key.categories.legacyconsole");
  private final ConsoleAudio audio = new ConsoleAudio();
  private final MenuHoverSound hoverSound = new MenuHoverSound();
  private boolean hoverInput;

  @Override
  public void receiveHostState(net.minecraft.nbt.NBTTagCompound data) {
    Minecraft.getMinecraft().addScheduledTask(() -> ConsoleHostOptions.receive(data));
  }

  @Override
  public void receivePlayerColorState(net.minecraft.nbt.NBTTagCompound data) {
    Minecraft.getMinecraft().addScheduledTask(() -> ClientPlayerColors.receive(data));
  }

  @Override
  public void receiveMapPlayers(int id, byte[] slots) {
    Minecraft.getMinecraft().addScheduledTask(() -> ClientMapPlayers.receive(id, slots));
  }

  @Override
  public void preInit(FMLPreInitializationEvent event) {
    ClientConfig.load(event.getModConfigurationDirectory());
    ClientRegistry.registerKeyBinding(crafting);
    ClientRegistry.registerKeyBinding(settings);
  }

  @Override
  public void init() {
    MinecraftForge.EVENT_BUS.register(this);
    MinecraftForge.EVENT_BUS.register(new dev.legacyconsole.client.loading.ConsoleLoading.Events());
    MinecraftForge.EVENT_BUS.register(audio);
    MinecraftForge.EVENT_BUS.register(new Ps4ItemTooltips());
    ConsoleAudio.installCodec();
    ((net.minecraft.client.resources.IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(new Ps4PackMusic());
    MinecraftForge.EVENT_BUS.register(new ConsoleHud());
    ((net.minecraft.client.resources.IReloadableResourceManager)
        Minecraft.getMinecraft().getResourceManager())
        .registerReloadListener(new ConsolePackPalette());
    ((net.minecraft.client.resources.IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager()).registerReloadListener(new Ps4MenuArt());
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public void bedNotice(ClientChatReceivedEvent event) {
    ITextComponent notice = LceHudMessages.bedNoticeInChat(event.getType(), event.getMessage());
    if (notice == null) return;

    Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(notice);
    event.setCanceled(true);
  }

  @SubscribeEvent
  public void connect(
      net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientConnectedToServerEvent e) {
    ClientPlayerColors.clear();
    ClientMapPlayers.clear();
    ConsoleHostOptions.clear();
  }

  @SubscribeEvent
  public void disconnect(
      net.minecraftforge.fml.common.network.FMLNetworkEvent.ClientDisconnectionFromServerEvent e) {
    Minecraft.getMinecraft()
        .addScheduledTask(
            () -> {
              ClientPlayerColors.clear();
              ClientMapPlayers.clear();
              ConsoleHostOptions.clear();
            });
  }

  @Override
  public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
    if (id != ConsoleContainer.PERSONAL && id != ConsoleContainer.TABLE) return null;
    return new ConsoleCraftingScreen(
        new ConsoleContainer(player, id == ConsoleContainer.TABLE, new BlockPos(x, y, z)));
  }

  @SubscribeEvent
  public void tick(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START) return;
    ConsoleBuiltinPacks.install();
    Minecraft mc = Minecraft.getMinecraft();
    if (ClientConfig.applyResolutionDefaults() && mc.currentScreen != null) {
      ScaledResolution resolution = new ScaledResolution(mc);
      mc.currentScreen.setWorldAndResolution(
          mc, resolution.getScaledWidth(), resolution.getScaledHeight());
    }
    if (mc.entityRenderer != null
        && !(mc.entityRenderer.getMapItemRenderer() instanceof ConsoleMapRenderer))
      ReflectionHelper.setPrivateValue(
          net.minecraft.client.renderer.EntityRenderer.class,
          mc.entityRenderer,
          new ConsoleMapRenderer(mc, mc.entityRenderer.getMapItemRenderer()),
          "theMapItemRenderer",
          "field_147709_v");
    if (mc.ingameGUI != null && !(mc.ingameGUI.getChatGUI() instanceof ConsoleChat))
      ReflectionHelper.setPrivateValue(
          GuiIngame.class,
          mc.ingameGUI,
          new ConsoleChat(mc, mc.ingameGUI.getChatGUI()),
          "persistantChatGUI",
          "field_73840_e");
    if (mc.guiAchievement != null && !(mc.guiAchievement instanceof ConsoleAchievement))
      mc.guiAchievement = new ConsoleAchievement(mc);
    audio.tick();
    ConsoleWorldLaunch.tick(mc);
    ControllerInput.INSTANCE.tick();
    ConsoleShield.releaseIfUnavailable();
    if (mc.player != null && !(mc.player.movementInput instanceof ConsoleMovement))
      mc.player.movementInput = new ConsoleMovement(mc.player.movementInput);
    while (crafting.isPressed())
      if (mc.player != null && mc.currentScreen == null && !mc.player.isSpectator())
        ConsoleScreens.craftingOrCreative();
    while (settings.isPressed())
      if (!(mc.currentScreen instanceof ConsoleSettingsScreen))
        mc.displayGuiScreen(
            new ConsoleSettingsScreen(
                mc.currentScreen instanceof GuiContainer ? null : mc.currentScreen));
  }

  @SubscribeEvent(priority = net.minecraftforge.fml.common.eventhandler.EventPriority.LOWEST)
  public void render(TickEvent.RenderTickEvent event) {
    if (event.phase == TickEvent.Phase.START) ControllerInput.INSTANCE.camera();
    else {
      ControllerInput.INSTANCE.framePresented();
      ConsoleDisplayGamma.present();
    }
  }

  @SubscribeEvent
  public void replaceScreen(GuiOpenEvent event) {
    // Recover/migrate the saved pack before another first-menu migration saves options.
    ConsoleBuiltinPacks.install();
    ClientConfig.applyResolutionDefaults();
    hoverSound.reset();
    hoverInput = false;
    dev.legacyconsole.client.input.ControllerMenus.reset();
    GuiScreen screen = event.getGui();
    // LCE UIController gates gameplay after every closed scene, including sign confirmation.
    if (screen == null && Minecraft.getMinecraft().currentScreen != null)
      ControllerInput.INSTANCE.blockAfterMenu();
    else if (screen != null) ControllerInput.INSTANCE.menuOpened();
    if (screen == null || !ClientConfig.consoleMenus) return;
    if (Minecraft.getMinecraft().world!=null && (screen instanceof ConsolePlayScreen
        || screen.getClass()==GuiWorldSelection.class || screen.getClass()==GuiMultiplayer.class)) {
      event.setGui(new ConsolePauseMenu());
      return;
    }
    if (OptifineMenus.handles(screen, Minecraft.getMinecraft().currentScreen)) {
      event.setGui(OptifineMenus.wrap(screen, Minecraft.getMinecraft().currentScreen));
    } else if (screen.getClass() == GuiMainMenu.class) {
      event.setGui(new ConsoleMainMenu());
    } else if (screen.getClass() == GuiChat.class)
      event.setGui(
          new ConsoleChatScreen(
              ReflectionHelper.getPrivateValue(
                  GuiChat.class, (GuiChat) screen, "defaultInputFieldText", "field_146409_v")));
    else if (screen.getClass() == GuiSleepMP.class) event.setGui(new ConsoleSleepScreen());
    else if (screen.getClass() == GuiGameOver.class)
      event.setGui(
          new ConsoleDeathScreen(
              ReflectionHelper.getPrivateValue(
                  GuiGameOver.class, (GuiGameOver) screen, "causeOfDeath", "field_184871_f")));
    else if (screen.getClass() == GuiIngameMenu.class) event.setGui(new ConsolePauseMenu());
    else if (screen.getClass() == GuiShareToLan.class) {
      event.setGui(null);
      ConsoleHostOptions.requestOpen(null);
    } else if (screen.getClass() == GuiWorldSelection.class)
      event.setGui(
          new ConsolePlayScreen(
              ReflectionHelper.getPrivateValue(
                  GuiWorldSelection.class,
                  (GuiWorldSelection) screen,
                  "prevScreen",
                  "field_184864_a"),
              0));
    else if (screen.getClass() == GuiMultiplayer.class)
      event.setGui(
          new ConsolePlayScreen(
              ReflectionHelper.getPrivateValue(
                  GuiMultiplayer.class, (GuiMultiplayer) screen, "parentScreen", "field_146798_g"),
              2));
    else if (screen.getClass() == GuiOptions.class)
      event.setGui(
          new ConsoleSettingsScreen(
              ReflectionHelper.getPrivateValue(
                  GuiOptions.class, (GuiOptions) screen, "lastScreen", "field_146441_g")));
    else if (screen.getClass() == GuiCreateFlatWorld.class)
      event.setGui(
          new ConsoleFlatWorld(worldParent(screen), ((GuiCreateFlatWorld) screen).getPreset()));
    else if (screen.getClass() == GuiCustomizeWorldScreen.class)
      event.setGui(
          new ConsoleCustomizedWorld(
              worldParent(screen), ((GuiCustomizeWorldScreen) screen).saveValues()));
    else if (screen.getClass() == GuiCreateWorld.class)
      event.setGui(
          new ConsoleCreateWorld(
              ReflectionHelper.getPrivateValue(
                  GuiCreateWorld.class,
                  (GuiCreateWorld) screen,
                  "parentScreen",
                  "field_146332_f")));
    else if (screen.getClass() == GuiContainerCreative.class)
      event.setGui(new ConsoleCreativeScreen(Minecraft.getMinecraft().player));
    else if (screen.getClass() == GuiScreenHorseInventory.class)
      event.setGui(
          new Ps4HorseScreen(
              (GuiScreenHorseInventory) screen,
              ReflectionHelper.getPrivateValue(
                  GuiScreenHorseInventory.class,
                  (GuiScreenHorseInventory) screen,
                  "horseEntity",
                  "field_147034_x")));
    else if (screen.getClass() == GuiRepair.class)
      event.setGui(new Ps4AnvilScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiEnchantment.class)
      event.setGui(new Ps4EnchantingScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiBeacon.class)
      event.setGui(new Ps4BeaconScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiFurnace.class)
      event.setGui(new Ps4FurnaceScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiShulkerBox.class)
      event.setGui(new Ps4ChestScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiChest.class
        && (((GuiContainer) screen).inventorySlots.inventorySlots.size() == 63
            || ((GuiContainer) screen).inventorySlots.inventorySlots.size() == 90))
      event.setGui(new Ps4ChestScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiBrewingStand.class)
      event.setGui(new ConsoleBrewingScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiMerchant.class)
      event.setGui(new ConsoleMerchantScreen((GuiMerchant) screen));
    else if (screen.getClass() == GuiChest.class
        || screen.getClass() == GuiDispenser.class
        || screen.getClass() == GuiHopper.class)
      event.setGui(new ConsoleStorageScreen((GuiContainer) screen));
    else if (screen.getClass() == GuiInventory.class)
      event.setGui(new ConsoleInventory(Minecraft.getMinecraft().player));
    else if (screen.getClass() == GuiEditSign.class)
      event.setGui(
          new ConsoleSignScreen(
              ReflectionHelper.getPrivateValue(
                  GuiEditSign.class, (GuiEditSign) screen, "tileSign", "field_146848_f")));
    // LCE Minecraft.cpp opens pause, inventory and crafting with eSFX_Press.
    // GuiOpenEvent runs on actual navigation, unlike initGui which also runs on resize.
    GuiScreen next = event.getGui();
    if (Minecraft.getMinecraft().currentScreen == null
        && (next instanceof ConsolePauseMenu
            || next instanceof ConsoleInventory
            || next instanceof ConsoleCreativeScreen
            || next instanceof ConsoleCraftingScreen)) ConsoleAudio.play("open");
  }

  private GuiCreateWorld worldParent(GuiScreen screen) {
    for (java.lang.reflect.Field field : screen.getClass().getDeclaredFields())
      if (GuiCreateWorld.class.isAssignableFrom(field.getType()))
        try {
          field.setAccessible(true);
          return (GuiCreateWorld) field.get(screen);
        } catch (IllegalAccessException e) {
          throw new IllegalStateException(e);
        }
    throw new IllegalStateException("Missing world creation parent");
  }

  @SubscribeEvent
  public void guiMouse(GuiScreenEvent.MouseInputEvent.Pre event) {
    ControllerCursor.mouseEvent();
    if (!ControllerCursor.active()
        && (org.lwjgl.input.Mouse.getEventDX() != 0 || org.lwjgl.input.Mouse.getEventDY() != 0))
      hoverInput = true;
  }

  @SubscribeEvent
  public void physicalKey(net.minecraftforge.fml.common.gameevent.InputEvent.KeyInputEvent event) {
    if (Keyboard.getEventKeyState()) ControllerCursor.mouse();
    ControllerInput.INSTANCE.useKeyEvent(Keyboard.getEventKey(), Keyboard.getEventKeyState());
  }

  @SubscribeEvent
  public void useMouse(net.minecraftforge.client.event.MouseEvent event) {
    if (ControllerInput.INSTANCE.useMouseEvent(event.getButton(), event.isButtonstate()))
      event.setCanceled(true);
  }

  @SubscribeEvent
  public void guiKeyboard(GuiScreenEvent.KeyboardInputEvent.Pre event) {
    if (Keyboard.getEventKeyState()) ControllerCursor.mouse();
    if (Keyboard.getEventKeyState()
        && Keyboard.getEventKey() == settings.getKeyCode()
        && !(event.getGui() instanceof ConsoleSettingsScreen)) {
      event.setCanceled(true);
      Minecraft.getMinecraft()
          .displayGuiScreen(
              new ConsoleSettingsScreen(
                  event.getGui() instanceof GuiContainer ? null : event.getGui()));
    }
  }

  @SubscribeEvent
  public void guiHover(GuiScreenEvent.DrawScreenEvent.Post event) {
    GuiButton found = null;
    List<GuiButton> buttons =
        ReflectionHelper.getPrivateValue(
            GuiScreen.class, event.getGui(), "buttonList", "field_146292_n");
    for (GuiButton button : buttons)
      if (button.enabled
          && button.visible
          && event.getMouseX() >= button.xPosition
          && event.getMouseX() < button.xPosition + button.width
          && event.getMouseY() >= button.yPosition
          && event.getMouseY() < button.yPosition + button.height) {
        found = button;
        break;
      }
    boolean pointerInput = !ControllerCursor.active() || ControllerCursor.pointerMode();
    int selection =
        pointerInput
            ? found == null ? MenuHoverSound.NONE : found.id
            : MenuFocus.id(event.getGui());
    if (hoverSound.observe(event.getGui(), selection, pointerInput && hoverInput))
      ConsoleAudio.play("focus");
    hoverInput = false;
    ControllerCursor.draw(event.getMouseX(), event.getMouseY());
  }
}
