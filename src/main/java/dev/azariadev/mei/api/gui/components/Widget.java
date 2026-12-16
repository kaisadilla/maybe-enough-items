package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public abstract class Widget
  extends AbstractWidget
  implements Renderable
{
  private Rect _bounds;
  private RenderContext _renderCtx = RenderContext.PLACEHOLDER;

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

  protected abstract void renderWidget (GuiGraphics g, RenderContext ctx);
}
