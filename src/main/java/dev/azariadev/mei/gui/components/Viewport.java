package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;

public abstract class Viewport extends Box {
  private int _scrollX = 0;
  private int _scrollY = 0;

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (hideOverflow()) GuiDraw.enableScissor(g, bounds());

    var outside = !bounds().contains(mouseX, mouseY);
    int localMouseX = outside ? Integer.MIN_VALUE : localX(mouseX);
    int localMouseY = outside ? Integer.MIN_VALUE : localY(mouseY);

    GuiDraw.withTranslation(
      g,
      bounds().left() - _scrollX,
      bounds().top() - _scrollY,
      () -> {
        for (var child : renderables()) {
          child.render(g, localMouseX, localMouseY, partialTick);
        }
      }
    );

    if (hideOverflow()) GuiDraw.disableScissor(g);
  }

  @Override
  protected int localX (int x) {
    return super.localX(x) + _scrollX;
  }

  @Override
  protected double localX (double x) {
    return super.localX(x) + _scrollX;
  }

  @Override
  protected int localY (int y) {
    return super.localY(y) + _scrollY;
  }

  @Override
  protected double localY (double y) {
    return super.localY(y) + _scrollY;
  }

  /**
   * The width of the content inside the viewport.
   */
  public abstract int contentWidth();

  /**
   * The height of the content inside the viewport.
   */
  public abstract int contentHeight();
}
