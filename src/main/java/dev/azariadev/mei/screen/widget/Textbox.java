package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class Textbox extends EditBox {
  private static final int HORIZONTAL_PADDING = 4;

  private Rect _box;

  public Textbox (Rect box, Font font, Component message) {
    super(font, box.left(), box.top(), box.width(), box.height(), message);
    setBordered(false);
    _box = box;
  }

  public void moveTo (Rect box) {
    _box = box;

    //super.setX(box.left());
    //super.setY(box.top());
    //super.setWidth(box.width());
    //super.setHeight(box.height());
    int textHeight = font.lineHeight;
    super.setX(box.left() + HORIZONTAL_PADDING + 1);
    super.setY((box.top() + (box.height() - textHeight) / 2) + 1);
    super.setWidth(box.width() - HORIZONTAL_PADDING * 2);
    super.setHeight(textHeight);
  }

  @Override
  public void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    int borderColor = isFocused() ? 0xffffffff : 0xff606060;

    GuiDraw.fill(g, _box, 0xff000000);
    super.renderWidget(g, mouseX, mouseY, partialTick);
    GuiDraw.drawBorder(g, _box.withPadding(1), borderColor, 1);
  }

  @Override
  public boolean isMouseOver(double mouseX, double mouseY) {
    return _box.contains(mouseX, mouseY);
  }

  @Override
  public boolean clicked (double mouseX, double mouseY) {
    var clicked = _box.contains(mouseX, mouseY);

    if (!clicked) setFocused(false);

    return clicked;
  }
}
