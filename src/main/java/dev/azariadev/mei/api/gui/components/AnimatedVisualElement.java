package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.textures.Texture;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class AnimatedVisualElement implements Renderable {
  private final Texture _tex;
  private final Rect _bounds;
  private final double _loopDuration;
  private final boolean _horizontal;
  private final boolean _reverseDirection;
  private final boolean _backwards;

  /**
   * @param tex The texture used to draw this visual element.
   * @param bounds The bounds within its parent in which to draw this.
   * @param loopDuration The duration of one complete loop of the animation, in
   *                     seconds.
   * @param horizontal True if the animation is horizontal, false if it's
   *                   vertical.
   * @param reverseDirection If true, it goes right-to-left or bottom-to-top
   *                         rather than the other way around.
   * @param backwards True if the animation goes from full to empty, rather than
   *                  the normal empty to full.
   */
  public AnimatedVisualElement (
    Texture tex,
    Rect bounds,
    double loopDuration,
    boolean horizontal,
    boolean reverseDirection,
    boolean backwards
  ) {
    if (loopDuration <= 0) {
      throw new IllegalArgumentException(
        "Loop duration must be greater than 0."
      );
    }

    _tex = tex;
    _bounds = bounds;
    _loopDuration = loopDuration;
    _horizontal = horizontal;
    _reverseDirection = reverseDirection;
    _backwards = backwards;
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    double prog = Mth.clamp(
      P.getAnimationProgressFromSeconds(_loopDuration), 0, 1
    );

    if (_backwards) prog = 1 - prog;

    int srcX = _tex.left();
    int srcY = _tex.top();
    int srcWidth = _tex.width();
    int srcHeight = _tex.height();

    int dstX = _bounds.left();
    int dstY = _bounds.top();
    int dstWidth = _bounds.width();
    int dstHeight = _bounds.height();

    if (_horizontal) {
      srcWidth = (int)(srcWidth * prog);
      dstWidth = (int)(dstWidth * prog);

      if (_reverseDirection) {
        srcX += _tex.width() - srcWidth;
        dstX += _bounds.width() - dstWidth;
      }
    }
    else {
      srcHeight = (int)(srcHeight * prog);
      dstHeight = (int)(dstHeight * prog);

      if (_reverseDirection) {
        srcY += _tex.height() - srcHeight;
        dstY += _bounds.height() - dstHeight;
      }
    }

    if (srcWidth <= 0 || srcHeight <= 0 || dstWidth <= 0 || dstHeight <= 0) {
      return;
    }

    GuiDraw.drawTexture(
      g,
      _tex.id(),
      dstX, dstY, dstWidth, dstHeight,
      srcX, srcY, srcWidth, srcHeight,
      _tex.textureWidth(), _tex.textureHeight()
    );
  }
}
