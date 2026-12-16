package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class Textbox extends EditBox implements Renderable {
  private static final int HORIZONTAL_PADDING = 4;

  private Rect _bounds;
  private RenderContext _renderCtx = RenderContext.PLACEHOLDER;

  public Textbox (Rect bounds, Font font, Component message) {
    super(
      font,
      bounds.left(), bounds.top(), bounds.width(), bounds.height(),
      message
    );

    setBordered(false);
    _bounds = bounds;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;

    int textHeight = font.lineHeight;
    super.setX(bounds.left() + HORIZONTAL_PADDING + 1);
    super.setY((bounds.top() + (bounds.height() - textHeight) / 2) + 1);
    super.setWidth(bounds.width() - HORIZONTAL_PADDING * 2);
    super.setHeight(textHeight);
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    _renderCtx = ctx;
    super.render(g, ctx.localMouseX(), ctx.localMouseY(), ctx.partialTick());
  }

  @Override
  public void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    int borderColor = isFocused() ? 0xffffffff : 0xff606060;

    GuiDraw.fill(g, _bounds, 0xff000000);
    super.renderWidget(g, mouseX, mouseY, partialTick);
    GuiDraw.drawSquare(g, _bounds.shrinkBy(1), borderColor, 1);
  }

  @Override
  public boolean isMouseOver(double mouseX, double mouseY) {
    return _bounds.contains(mouseX, mouseY);
  }

  @Override
  public boolean clicked (double mouseX, double mouseY) {
    var clicked = _bounds.contains(mouseX, mouseY);

    if (!clicked) setFocused(false);

    return clicked;
  }
}
