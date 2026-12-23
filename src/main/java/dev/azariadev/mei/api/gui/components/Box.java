package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * An extensible class to draw to the screen. Box defines a rectangle in the
 * screen that considers "its area", then draws its elements relative to that
 * rectangle (optionally hiding overflow). Box also passes down GUI events to
 * its children and decides whether a tooltip should be shown. Boxes can handle
 * any Renderable, including other Boxes.
 */
public abstract class Box
  extends AbstractContainerEventHandler
  implements net.minecraft.client.gui.components.Renderable, Renderable
{
  private Rect _bounds = Rect.EMPTY;
  private boolean _hideOverflow = false;

  /**
   * Returns a list of elements this box draws to the screen.
   */
  public abstract List<? extends Renderable> renderables ();

  /**
   * Returns a list of elements in this box that participate in input.
   */
  public abstract List<? extends GuiEventListener> eventListeners ();

  /**
   * Returns a list of elements in this box that are updated each frame before
   * being rendered.
   */
  public List<? extends Updater> updaters() {
    return List.of();
  }

  public Box () {

  }

  public Box (Rect bounds) {
    _bounds = bounds;
  }

  public Box (boolean hideOverflow) {
    _hideOverflow = hideOverflow;
  }

  public Box (Rect bounds, boolean hideOverflow) {
    _bounds = bounds;
    _hideOverflow = hideOverflow;
  }

  public Rect bounds () {
    return _bounds;
  }

  public boolean hideOverflow () {
    return _hideOverflow;
  }

  public void setHideOverflow (boolean val) {
    _hideOverflow = val;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;
  }

  @Override
  public final void render (
    @NonNull GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    var ctx = new RenderContext(mouseX, mouseY, 0, 0, partialTick);

    render(g, ctx);

    var tooltip = getTooltip(mouseX, mouseY);

    if (!tooltip.isEmpty()) {
      tooltip.draw(g, mouseX, mouseY, partialTick);
    }
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    if (!updaters().isEmpty()) {
      float deltaTime = Minecraft.getInstance().getDeltaFrameTime() /
        SharedConstants.TICKS_PER_SECOND;

      for (var updater : updaters()) {
        try {
          updater.update(deltaTime);
        }
        catch (Exception ignored) {

        }
      }
    }

    var childrenCtx = ctx.translated(_bounds.left(), _bounds.top());

    if (_hideOverflow) GuiDraw.enableScissor(g, _bounds);

    try {
      renderRelative(g, () -> {
        for (var r : renderables()) {
          r.render(g, childrenCtx);
        }
      });
    }
    finally {
      if (_hideOverflow) GuiDraw.disableScissor(g);
    }
  }

  @Override
  public MeiTooltip getTooltip (int mouseX, int mouseY) {
    var localMouseX = localX(mouseX);
    var localMouseY = localY(mouseY);

    for (var child : renderables()) {
      var tooltip = child.getTooltip(localMouseX, localMouseY);

      if (!tooltip.isEmpty()) return tooltip;
    }

    return MeiTooltip.EMPTY;
  }

  protected void renderRelative (
    GuiGraphics g, Runnable callback
  ) {
    GuiDraw.withTranslation(g, _bounds.left(), _bounds.top(), callback);
  }

  @Override
  public final @NonNull List<? extends GuiEventListener> children () {
    return eventListeners();
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return x >= _bounds.left()
      && x < _bounds.right()
      && y >= _bounds.top()
      && y < _bounds.bottom();
  }

  @Override
  public final boolean mouseClicked (double x, double y, int button) {
    if (_hideOverflow && !isMouseOver(x, y)) return false;

    var localX = localX(x);
    var localY = localY(y);

    if (super.mouseClicked(localX, localY, button)) return true;
    return onMouseClicked(localX, localY, button);
  }

  protected boolean onMouseClicked (double x, double y, int button) {
    return false;
  }

  @Override
  public final boolean mouseReleased (double x, double y, int button) {
    var localX = localX(x);
    var localY = localY(y);

    if (super.mouseReleased(localX, localY, button)) return true;
    return onMouseReleased(localX, localY, button);
  }

  protected boolean onMouseReleased (double x, double y, int button) {
    return false;
  }

  @Override
  public final boolean mouseDragged (
    double x, double y, int button, double dragX, double dragY
  ) {
    var localX = localX(x);
    var localY = localY(y);

    if (super.mouseDragged(localX, localY, button, dragX, dragY)) return true;
    return onMouseDragged(localX, localY, button, dragX, dragY);
  }

  protected boolean onMouseDragged (
    double localX, double localY, int button, double dragX, double dragY
  ) {
    return false;
  }


  @Override
  public final void mouseMoved (double x, double y) {
    var localX = localX(x);
    var localY = localY(y);

    for (var listener : eventListeners()) {
      listener.mouseMoved(localX, localY);
    }

    onMouseMoved(localX, localY);
  }

  protected void onMouseMoved (double localX, double localY) {}

  @Override
  public final boolean mouseScrolled (double x, double y, double delta) {
    if (!isMouseOver(x, y)) return false;

    var localX = localX(x);
    var localY = localY(y);

    if (super.mouseScrolled(localX, localY, delta)) return true;
    return onMouseScrolled(localX, localY, delta);
  }

  protected boolean onMouseScrolled (
    double localX, double localY, double delta
  ) {
    return false;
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
}
