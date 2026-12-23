package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class CenteredString extends VisualElement {
  private @Nullable Component _string;
  private int _defaultColor;
  private boolean _centerVertical;
  private int _offsetY;

  private int _backgroundCol = 0x00000000;

  public CenteredString (Component string, int defaultColor) {
    _string = string;
    _defaultColor = defaultColor;
  }

  public void setString (@Nullable Component string) {
    _string = string;
  }

  public void setDefaultColor (int color) {
    _defaultColor = color;
  }

  public void setCenterVertical (boolean centerVertical) {
    _centerVertical = centerVertical;
  }

  /**
   * Offsets the text in the y axis by the amount of pixels given.
   */
  public void setOffsetY (int val) {
    _offsetY = val;
  }

  public void setBackgroundColor (int color) {
    _backgroundCol = color;
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    if (_string == null) return;

    if (_backgroundCol != 0x00000000) {
      GuiDraw.fill(g, bounds(), _backgroundCol);
    }

    var font = Minecraft.getInstance().font;

    g.drawCenteredString(
      font,
      _string,
      bounds().centerX(),
      (_centerVertical ? bounds().textVerticalCenter(font) : 0) + _offsetY,
      _defaultColor
    );
  }
}
