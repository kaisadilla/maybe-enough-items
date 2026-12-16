package dev.azariadev.mei.mei.screen;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.api.screen.MeiOverlayTarget;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.util.Math2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/**
 * A static class that contains the available spaces in whichever screen is
 * currently open.
 */
public final /*static*/ class ScreenSpace {
  private ScreenSpace () {}

  private record State (
    int screenWidth,
    int screenHeight,
    Rect left,
    Rect top,
    Rect right,
    Rect bottom
  ) {
    private static State empty() {
      return new State(0, 0, Rect.EMPTY, Rect.EMPTY, Rect.EMPTY, Rect.EMPTY);
    }
  }

  private static final Logger LOGGER = LogUtils.getLogger();

  private static volatile State _state = State.empty();

  public static int screenWidth () {
    return _state.screenWidth;
  }

  public static int screenHeight () {
    return _state.screenHeight;
  }

  public static Rect left () {
    return _state.left;
  }

  public static Rect top () {
    return _state.top;
  }

  public static Rect right () {
    return _state.right;
  }

  public static Rect bottom () {
    return _state.bottom;
  }

  static void update (
    int screenWidth,
    int screenHeight,
    int guiLeft,
    int guiTop,
    int guiWidth,
    int guiHeight
  ) {
    int left = Math2.clamp(guiLeft, 0, screenWidth);
    int top = Math2.clamp(guiTop, 0, screenHeight);
    int right = Math2.clamp(guiLeft + guiWidth, 0, screenWidth);
    int bottom = Math2.clamp(guiTop + guiHeight, 0, screenHeight);

    _state = new State(
      screenWidth,
      screenHeight,
      new Rect(0, 0, left, screenHeight), // left rect
      new Rect(0, 0, screenWidth, top), // top rect
      new Rect(right, 0, screenWidth, screenHeight), // right rect
      new Rect(0, bottom, screenWidth, screenHeight) // bottom rect
    );
  }

  static void clear () {
    _state = State.empty();
  }

  @Mod.EventBusSubscriber(
    modid = Main.MOD_ID,
    bus = Mod.EventBusSubscriber.Bus.FORGE,
    value = Dist.CLIENT
  )
  public static class ForgeEvents {
    private ForgeEvents () {}

    private static @Nullable Screen _lastScreen = null;

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onScreenInit (ScreenEvent.Init.Post evt) {
      var screen = evt.getScreen();

      // Sometimes screens immediately open other screens (e.g. Inventory ->
      // CreativeInventory). Post would trigger from innermost to outermost,
      // leaving a bad state. We avoid that by ignoring events from screens
      // that aren't the screen we are currently showing.
      if (Minecraft.getInstance().screen != screen) return;

      if (screen instanceof MeiOverlayTarget target) {
        if (_lastScreen != screen) {
          LOGGER.debug(
            "Opened new MEI target: {}", screen.getClass().getName()
          );
          _lastScreen = screen;
        }

        var rect = target.getGuiRect();

        ScreenSpace.update(
          screen.width,
          screen.height,
          rect.left(),
          rect.top(),
          rect.width(),
          rect.height()
        );
      }
      else if (screen instanceof AbstractContainerScreen<?> container) {
        if (_lastScreen != screen) {
          LOGGER.debug("Opened new screen: {}", screen.getClass().getName());
          _lastScreen = screen;
        }

        ScreenSpace.update(
          screen.width,
          screen.height,
          container.getGuiLeft(),
          container.getGuiTop(),
          container.getXSize(),
          container.getYSize()
        );
      }
      else {
        _lastScreen = null;
        ScreenSpace.clear();
      }
    }

    @SubscribeEvent
    public static void onScreenClosing (ScreenEvent.Closing evt) {
      if (evt.getScreen() != _lastScreen) return;

      _lastScreen = null;
      ScreenSpace.clear();
    }
  }
}
