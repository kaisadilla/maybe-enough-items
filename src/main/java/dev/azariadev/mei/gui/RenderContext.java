package dev.azariadev.mei.gui;

/**
 *
 * @param screenMouseX The absolute x position of the mouse.
 * @param screenMouseY The absolute y position of the mouse.
 * @param screenOriginX The absolute x position of this element.
 * @param screenOriginY The absolute y position of this element.
 */
public record RenderContext (
  int screenMouseX,
  int screenMouseY,
  int screenOriginX,
  int screenOriginY
) {
  /**
   * Returns the x position of the mouse relative to this element.
   */
  public int localMouseX () {
    return screenMouseX - screenOriginX;
  }

  /**
   * Returns the y position of the mouse relative to this element.
   */
  public int localMouseY () {
    return screenMouseY - screenOriginX;
  }
}
