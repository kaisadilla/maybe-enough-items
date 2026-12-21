package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.types.Rect;

/**
 * @param screenMouseX The absolute left position of the mouse.
 * @param screenMouseY The absolute top position of the mouse.
 * @param originX The absolute left position of the parent.
 * @param originY The absolute top position of the parent.
 */
public record RenderContext(
  int screenMouseX,
  int screenMouseY,
  int originX,
  int originY,
  float partialTick
) {
  public static final RenderContext PLACEHOLDER =
    new RenderContext(0, 0, 0, 0, 0);

  /**
   * Returns the left position of the mouse relative to this element.
   */
  public int localMouseX () {
    return screenMouseX - originX;
  }

  /**
   * Returns the top position of the mouse relative to this element.
   */
  public int localMouseY () {
    return screenMouseY - originY;
  }

  public RenderContext translated (int x, int y) {
    return new RenderContext(
      screenMouseX, screenMouseY, originX + x, originY + y, partialTick
    );
  }


  public int toScreenX (int x) {
    return x + originX;
  }

  public int toScreenY (int y) {
    return y + originY;
  }

  public Rect toScreen (Rect localBounds) {
    return localBounds.translate(originX, originY);
  }
}
