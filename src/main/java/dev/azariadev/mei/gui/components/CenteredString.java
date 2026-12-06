package dev.azariadev.mei.gui.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public class CenteredString extends Widget {
  private @Nullable Component _string;
  private int _defaultColor;
  private boolean _centerVertical;

  public CenteredString (Component string, int defaultColor) {
    super(string);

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

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (_string == null) return;

    var font = Minecraft.getInstance().font;

    g.drawCenteredString(
      font,
      _string,
      bounds().centerX(),
      _centerVertical ? bounds().textVerticalCenter(font) + 2 : 0,
      _defaultColor
    );
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {
    defaultButtonNarrationText(out);
  }
}
