package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.function.IntConsumer;

public class TextureButton extends Widget {
  public static final int SMALLEST_SIZE = 12;

  private static final int TEX_SIZE = 256;

  private static final ResourceLocation TEX_DEFAULT_BUTTONS =
    P.getId("mei", "textures/gui/buttons.png");

  private final ResourceLocation _tex;
  private final int _texX;
  private final int _texY;
  private final int _texWidth;
  private final int _texHeight;
  private boolean _isDisabled = false;

  private IntConsumer _clickHandler;
  private int _lastMouseBtn = -1;

  public TextureButton (
    Rect bounds,
    Component message,
    IntConsumer clickHandler,
    ResourceLocation texture,
    int texX, int texY
  ) {
    super(bounds, message);

    _tex = texture;
    _texX = texX;
    _texY = texY;
    _texWidth = bounds.width();
    _texHeight = bounds.height();

    _clickHandler = clickHandler;
  }

  // region Factory
  public static TextureButton prevSmallestButton (
    Vec2 topLeft, IntConsumer clickHandler
  ) {
    return new TextureButton(
      topLeft.asTopLeft(SMALLEST_SIZE, SMALLEST_SIZE),
      Component.empty(),
      clickHandler,
      TEX_DEFAULT_BUTTONS,
      0, 0
    );
  }
  public static TextureButton nextSmallestButton (
    Vec2 topLeft, IntConsumer clickHandler
  ) {
    return new TextureButton(
      topLeft.asTopLeft(SMALLEST_SIZE, SMALLEST_SIZE),
      Component.empty(),
      clickHandler,
      TEX_DEFAULT_BUTTONS,
      12, 0
    );
  }

  // endregion Factory

  public void setDisabled (boolean val) {
    _isDisabled = val;
  }

  @Override
  protected void renderWidget (GuiGraphics g, RenderContext ctx) {
    int offset = _isDisabled ? 2
      : isHovered ? 1
      : 0;

    GuiDraw.drawTexture(
      g,
      _tex,
      bounds(),
      _texX, _texY + (offset * _texHeight),
      _texWidth, _texHeight,
      TEX_SIZE, TEX_SIZE
    );
  }

  @Override
  public boolean mouseClicked (double x, double y, int btn) {
    _lastMouseBtn = btn;
    return super.mouseClicked(x, y, btn);
  }

  @Override
  public final void onClick (double x, double y) {
    _clickHandler.accept(_lastMouseBtn);
    System.out.println("Clicked texturebutton!");
  }

  @Override
  public void playDownSound (SoundManager pHandler) {
    if (!_isDisabled) super.playDownSound(pHandler);
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
