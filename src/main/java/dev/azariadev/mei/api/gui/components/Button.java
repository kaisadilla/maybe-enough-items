package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public class Button
  extends net.minecraft.client.gui.components.Button
  implements Renderable
{
  public Button (Rect bounds, Component content, OnPress pressHandler) {
    super(
      bounds.left(), bounds.top(), bounds.width(), bounds.height(),
      content,
      pressHandler,
      net.minecraft.client.gui.components.Button.DEFAULT_NARRATION
    );
  }

  public Button (Component content, OnPress pressHandler) {
    this(Rect.EMPTY, content, pressHandler);
  }

  public void moveTo (Rect bounds) {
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
