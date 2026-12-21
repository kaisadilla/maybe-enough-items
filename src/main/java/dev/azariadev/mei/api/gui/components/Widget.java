package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public abstract class Widget
  extends AbstractWidget
  implements Renderable
{
  protected static final int MOUSE_LEFT_BTN = GLFW.GLFW_MOUSE_BUTTON_LEFT;
  protected static final int MOUSE_RIGHT_BTN = GLFW.GLFW_MOUSE_BUTTON_RIGHT;

  private Rect _bounds;
  private RenderContext _renderCtx = RenderContext.PLACEHOLDER;

  private int _lastMouseBtn = -1;

  public Widget (Rect bounds, Component message) {
    super(
      bounds.left(), bounds.top(), bounds.width(), bounds.height(), message
    );

    _bounds = bounds;
  }

  public Widget (Component message) {
    this(Rect.EMPTY, message);
  }

  public Rect bounds () {
    return _bounds;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;

    super.setX(bounds.left());
    super.setY(bounds.top());
    super.setWidth(bounds.width());
    super.setHeight(bounds.height());
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    _renderCtx = ctx;
    super.render(g, ctx.localMouseX(), ctx.localMouseY(), ctx.partialTick());
  }

  @Override
  protected final void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    renderWidget(g, _renderCtx);
  }

  /**
   * Returns the last mouse button pressed. This can be used inside onClick to
   * know which mouse button was used for that click.
   */
  protected final int lastMouseButton () {
    return _lastMouseBtn;
  }

  protected abstract void renderWidget (GuiGraphics g, RenderContext ctx);

  @Override
  public boolean mouseClicked (double x, double y, int btn) {
    _lastMouseBtn = btn;
    return super.mouseClicked(x, y, btn);
  }

  @Override
  protected boolean isValidClickButton (int btn) {
    return btn == GLFW.GLFW_MOUSE_BUTTON_LEFT
      || btn == GLFW.GLFW_MOUSE_BUTTON_RIGHT;
  }

  @Override
  public final void onClick (double x, double y) {
    onClick(_lastMouseBtn, x, y);

    if (_lastMouseBtn == MOUSE_LEFT_BTN) onLeftClick(x, y);
  }

  protected void onClick (int btn, double x, double y) {}

  /**
   * A callback that triggers when this was clicked with the left button of the
   * mouse. If onClick is also defined, this will execute afterward.
   */
  protected void onLeftClick (double x, double y) {}
}
