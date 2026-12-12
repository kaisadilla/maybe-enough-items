package dev.azariadev.mei.gui.elements;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.types.IntBiConsumer;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;

import java.util.List;

public abstract class _LEGACY_Box
  extends AbstractContainerEventHandler
  implements Renderable
{
  private Rect _bounds = Rect.EMPTY;

  private boolean _hideOverflow = false;

  public _LEGACY_Box () {

  }

  public _LEGACY_Box (Rect bounds) {
    _bounds = bounds;
  }

  public _LEGACY_Box (boolean hideOverflow) {
    _hideOverflow = hideOverflow;
  }

  public _LEGACY_Box (Rect bounds, boolean hideOverflow) {
    _bounds = bounds;
    _hideOverflow = hideOverflow;
  }

  public Rect bounds () {
    return _bounds;
  }

  public boolean hideOverflow () {
    return _hideOverflow;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    renderInside(g, mouseX, mouseY, (localMouseX, localMouseY) -> {
      for (var child : renderables()) {
        child.render(g, localMouseX, localMouseY, partialTick);
      }
    });

    int localMouseX = localX(mouseX);
    int localMouseY = localY(mouseY);

    //for (var child : renderables()) {
    //  if (child instanceof WithTooltip withTooltip) {
    //    var tooltip = withTooltip.getTooltip(localMouseX, localMouseY);
//
    //    if (!tooltip.isEmpty()) {
    //      GuiDraw.renderTooltip(g, tooltip, mouseX, mouseY);
    //    }
    //  }
    //}
  }

  /**
   * Executes the callback given translating draw calls to a new coordinate
   * system relative to this box's boundaries, and clipping overflow when
   * needed.
   */
  public void renderInside (
    GuiGraphics g, int mouseX, int mouseY, IntBiConsumer callback
  ) {
    renderInside(g, _hideOverflow, mouseX, mouseY, callback);
  }

  /**
   * Executes the callback given translating draw calls to a new coordinate
   * system relative to this box's boundaries, and clipping overflow when
   * needed.
   */
  public void renderInside (
    GuiGraphics g,
    boolean hideOverflow,
    int mouseX, int mouseY,
    IntBiConsumer callback
  ) {
    if (hideOverflow) GuiDraw.enableScissor(g, _bounds);

    try {
      var outside = !_bounds.contains(mouseX, mouseY);
      int localMouseX = outside ? Integer.MIN_VALUE : localX(mouseX);
      int localMouseY = outside ? Integer.MIN_VALUE : localY(mouseY);

      GuiDraw.withTranslation(
        g,
        _bounds.left(),
        _bounds.top(),
        () -> callback.accept(localMouseX, localMouseY)
      );
    }
    finally {
      if (hideOverflow) GuiDraw.disableScissor(g);
    }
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
    return x - _bounds.left();
  }

  protected double localX (double x) {
    return x - _bounds.left();
  }

  protected int localY (int y) {
    return y - _bounds.top();
  }

  protected double localY (double y) {
    return y - _bounds.top();
  }

  /**
   * Returns the list of elements that must be rendered by this box.
   */
  public abstract List<? extends Renderable> renderables();
}
