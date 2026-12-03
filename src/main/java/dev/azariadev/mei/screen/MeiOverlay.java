package dev.azariadev.mei.screen;

import dev.azariadev.mei.Main;
import dev.azariadev.mei.screen.widget.ItemAtlas;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jspecify.annotations.Nullable;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.FORGE,
  value = Dist.CLIENT
)
public final /*static*/ class MeiOverlay {
  private MeiOverlay () {}

  private static @Nullable ItemAtlas _atlas;

  @SubscribeEvent
  public static void onScreenInit (ScreenEvent.Init.Post evt) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;

    if (_atlas == null) _atlas = new ItemAtlas();
    _atlas.moveTo(ScreenSpace.right());
    _atlas.update();

    evt.addListener(_atlas);
  }

  @SubscribeEvent
  public static void onMouseButtonPressedPost (
    ScreenEvent.MouseButtonPressed.Post evt
  ) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;
    if (_atlas == null) return;

    if (!_atlas.isMouseOver(evt.getMouseX(), evt.getMouseY())) {
      _atlas.setFocused(null);
    }
  }

  @SubscribeEvent
  public static void onMouseScrolled (ScreenEvent.MouseScrolled.Pre evt) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;

    double mouseX = evt.getMouseX();
    double mouseY = evt.getMouseY();

    var delta = evt.getScrollDelta();

    if (_atlas != null && _atlas.mouseScrolled(mouseX, mouseY, delta)) {
      evt.setCanceled(true);
    }
  }
}
