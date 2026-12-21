package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class Button
  extends net.minecraft.client.gui.components.Button
  implements Renderable
{
  private Rect _bounds;

  public Button (Rect bounds, Component content, OnPress pressHandler) {
    super(
      bounds.left(), bounds.top(), bounds.width(), bounds.height(),
      content,
      pressHandler,
      net.minecraft.client.gui.components.Button.DEFAULT_NARRATION
    );

    _bounds = bounds;
  }

  public Button (Component content, OnPress pressHandler) {
    this(Rect.EMPTY, content, pressHandler);
  }

  public Rect bounds () {
    return _bounds;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;

    setX(bounds.left());
    setY(bounds.top());
    setWidth(bounds.width());
    setHeight(bounds.height());
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    render(g, ctx.localMouseX(), ctx.localMouseY(), ctx.partialTick());
  }
}
