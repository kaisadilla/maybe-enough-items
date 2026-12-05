package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;

import java.util.List;

public abstract class Viewport
  extends AbstractContainerEventHandler
  implements Renderable
{
  private Rect _bounds = Rect.EMPTY;
  private int _scrollX = 0;
  private int _scrollY = 0;

  private boolean _hideOverflow = true;

  public Rect bounds () {
    return _bounds;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (_hideOverflow) GuiDraw.enableScissor(g, _bounds);

    var outside = !_bounds.contains(mouseX, mouseY);
    int localMouseX = outside ? Integer.MIN_VALUE : localX(mouseX);
    int localMouseY = outside ? Integer.MIN_VALUE : localY(mouseY);

    GuiDraw.withTranslation(
      g,
      _bounds.left() - _scrollX,
      _bounds.top() - _scrollY,
      () -> {
        for (var child : renderables()) {
          child.render(g, localMouseX, localMouseY, partialTick);
        }
      }
    );

    if (_hideOverflow) g.disableScissor();
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _bounds.contains((int)x, (int)y);
  }

  @Override
  public boolean mouseClicked (double x, double y, int button) {
    if (!isMouseOver(x, y)) return false;

    return super.mouseClicked(localX(x), localY(y), button);
  }

  @Override
  public boolean mouseReleased (double x, double y, int button) {
    return super.mouseReleased(localX(x), localY(y), button);
  }

  @Override
  public boolean mouseDragged (
    double x, double y, int button, double dragX, double dragY
  ) {
    return super.mouseDragged(localX(x), localY(y), button, dragX, dragY);
  }

  @Override
  public void mouseMoved (double x, double y) {
    super.mouseMoved(localX(x), localY(y));
  }

  @Override
  public boolean mouseScrolled (double x, double y, double delta) {
    if (!isMouseOver(x, y)) return false;

    return super.mouseScrolled(localX(x), localY(y), delta);
  }

  protected void setHideOverflow (boolean hideOverflow) {
    _hideOverflow = hideOverflow;
  }

  protected int localX (int x) {
    return x - _bounds.left() + _scrollX;
  }

  protected double localX (double x) {
    return x - _bounds.left() + _scrollX;
  }

  protected int localY (int y) {
    return y - _bounds.top() + _scrollY;
  }

  protected double localY (double y) {
    return y - _bounds.top() + _scrollY;
  }

  /**
   * Returns the list of elements that must be rendered by this viewport.
   */
  public abstract List<? extends Renderable> renderables();

  /**
   * The width of the content inside the viewport.
   */
  public abstract int contentWidth();

  /**
   * The height of the content inside the viewport.
   */
  public abstract int contentHeight();
}
