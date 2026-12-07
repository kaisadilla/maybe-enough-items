package dev.azariadev.mei.screen;

import dev.azariadev.mei.types.Rect;

public interface MeiOverlayTarget {
  /**
   * If true, the item atlas will be rendered on this screen.
   */
  boolean rendersAtlas();
  Rect getGuiRect();
}
