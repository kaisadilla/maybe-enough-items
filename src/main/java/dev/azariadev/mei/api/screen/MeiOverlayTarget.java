package dev.azariadev.mei.api.screen;

import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.screens.Screen;

public interface MeiOverlayTarget {
  /**
   * If true, the item atlas will be rendered on this screen.
   */
  boolean rendersAtlas();

  /**
   * Returns the boundaries of the GUI element rendered by this screen.
   */
  Rect getGuiRect();

  /**
   * Returns the screen this screen returns to when closed.
   */
  Screen getPrevScreen();
}
