package dev.azariadev.mei.mei.screen;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.api.events.AtlasCatalogUpdateEvent;
import dev.azariadev.mei.api.screen.MeiOverlayTarget;
import dev.azariadev.mei.mei.atlas.AtlasCatalog;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import dev.azariadev.mei.mei.gui.elements.ItemAtlas;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.FORGE,
  value = Dist.CLIENT
)
public final /*static*/ class MeiOverlay {
  private MeiOverlay () {}

  private static @Nullable ItemAtlas _atlas;

  public static void registerMeiEvents () {
    Main.EVENT_BUS.addListener(MeiOverlay::onAtlasCatalogUpdate);
  }

  public static @Nullable ItemAtlas getAtlasWidget () {
    return _atlas;
  }

  @SubscribeEvent
  public static void onScreenInit (ScreenEvent.Init.Post evt) {
    if (!isTargetScreen(evt.getScreen())) return;

    if (_atlas == null) {
      var addRestTab = Config.addRestTab();
      var tabs = AtlasCatalog.getTabs(addRestTab);

      var tmp = new ArrayList<AtlasTab>();
      tmp.addAll(tabs);
      tmp.addAll(tabs);
      tmp.addAll(tabs);

      _atlas = new ItemAtlas();
      _atlas.updateInfo(tmp);
    }

    _atlas.moveTo(ScreenSpace.right());

    evt.addListener(_atlas);
  }

  public static void onAtlasCatalogUpdate (AtlasCatalogUpdateEvent evt) {
    var addRestTab = Config.addRestTab();
    var tabs = AtlasCatalog.getTabs(addRestTab);

    if (_atlas != null) _atlas.updateInfo(tabs);
  }

  @SubscribeEvent
  public static void onMouseButtonPressedPost (
    ScreenEvent.MouseButtonPressed.Post evt
  ) {
    if (!isTargetScreen(evt.getScreen())) return;
    if (_atlas == null) return;

    if (!_atlas.isMouseOver(evt.getMouseX(), evt.getMouseY())) {
      _atlas.setFocused(null);
    }
  }

  @SubscribeEvent
  public static void onMouseScrolled (ScreenEvent.MouseScrolled.Pre evt) {
    if (!isTargetScreen(evt.getScreen())) return;

    double mouseX = evt.getMouseX();
    double mouseY = evt.getMouseY();

    var delta = evt.getScrollDelta();

    if (_atlas != null && _atlas.mouseScrolled(mouseX, mouseY, delta)) {
      evt.setCanceled(true);
    }
  }

  @SubscribeEvent
  public static void onKeyPressedPre (ScreenEvent.KeyPressed.Pre evt) {
    if (!isTargetScreen(evt.getScreen())) return;
    if (_atlas == null || !_atlas.isSearchboxFocused()) return;
    if (evt.getKeyCode() == GLFW.GLFW_KEY_ESCAPE) return;

    _atlas.keyPressed(evt.getKeyCode(), evt.getScanCode(), evt.getModifiers());

    evt.setCanceled(true);
  }

  @SubscribeEvent
  public static void onCharacterTypedPre (ScreenEvent.CharacterTyped.Pre evt) {
    if (!isTargetScreen(evt.getScreen())) return;
    if (_atlas == null || !_atlas.isSearchboxFocused()) return;

    _atlas.charTyped(evt.getCodePoint(), evt.getModifiers());

    evt.setCanceled(true);
  }

  private static boolean isTargetScreen (Screen screen) {
    return screen instanceof AbstractContainerScreen<?> ||
      screen instanceof MeiOverlayTarget;
  }
}
