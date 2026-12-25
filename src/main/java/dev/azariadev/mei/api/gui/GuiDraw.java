package dev.azariadev.mei.api.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import dev.azariadev.mei.api.gui.textures.StretchNineSliceTexture;
import dev.azariadev.mei.api.gui.textures.Texture;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Contains static functions that replace or expand GuiGraphic's
 * functionalities.
 */
public final /*static*/ class GuiDraw {
  private GuiDraw () {}

  private static final int MAX_TOOLTIP_TEXT_WIDTH = 200;
  private static final int DEFAULT_TEXT_COL = 0xffffffff;

  /**
   * Applies the callback given at the z-index given.
   */
  public static void withZ (GuiGraphics g, int z, Runnable payload) {
    g.pose().pushPose();
    try {
      g.pose().translate(0, 0, z);
      payload.run();
    }
    finally {
      g.pose().popPose();
    }
  }

  public static void withTranslation (
    GuiGraphics g, int x, int y, Runnable payload
  ) {
    g.pose().pushPose();
    try {
      g.pose().translate(x, y, 0);
      payload.run();
    }
    finally {
      g.pose().popPose();
    }
  }

  public static void withTint (
    GuiGraphics gr, float r, float g, float b, float a, Runnable payload
  ) {
    gr.flush();

    float[] prev = RenderSystem.getShaderColor().clone();
    gr.setColor(r, g, b, a);

    try {
      payload.run();
      gr.flush();
    }
    finally {
      gr.setColor(prev[0], prev[1], prev[2], prev[3]);
    }
  }

  public static void enableScissor (GuiGraphics g, Rect box) {
    g.flush();
    g.enableScissor(box.left(), box.top(), box.right(), box.bottom());
  }

  public static void disableScissor (GuiGraphics g) {
    g.flush();
    g.disableScissor();
  }

  public static void withScissor (GuiGraphics g, Rect box, Runnable payload) {
    enableScissor(g, box);
    try {
      payload.run();
    }
    finally {
      disableScissor(g);
    }
  }

  public static void fill (GuiGraphics g, Rect rect, int color) {
    g.fill(rect.left(), rect.top(), rect.right(), rect.bottom(), color);
  }

  public static void fill (GuiGraphics g, Rect rect, int color, int z) {
    g.fill(rect.left(), rect.top(), rect.right(), rect.bottom(), z, color);
  }

  public static void drawSquare (
    GuiGraphics g, Rect rect, int color, int thickness
  ) {
    // Left
    g.fill(
      rect.left(),
      rect.top() + thickness,
      rect.left() + thickness,
      rect.bottom() - thickness,
      color
    );

    // Top
    g.fill(
      rect.left(),
      rect.top(),
      rect.right(),
      rect.top() + thickness,
      color
    );

    // Right
    g.fill(
      rect.right() - thickness,
      rect.top() + thickness,
      rect.right(),
      rect.bottom() - thickness,
      color
    );

    // Bottom
    g.fill(
      rect.left(),
      rect.bottom() - thickness,
      rect.right(),
      rect.bottom(),
      color
    );
  }

  public static void enableBlend () {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
  }

  public static void renderFakeItem (
    GuiGraphics g, ItemStack stack, int x, int y
  ) {
    g.renderFakeItem(stack, x, y);
    g.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
  }

  public static void renderRealItem (
    GuiGraphics g, ItemStack stack, int x, int y
  ) {
    g.renderItem(stack, x, y);
    g.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
  }

  public static void renderTooltip (
    GuiGraphics g,
    Component tooltip,
    int mouseX,
    int mouseY
  ) {
    g.renderTooltip(
      Minecraft.getInstance().font,
      tooltip,
      mouseX,
      mouseY
    );
  }

  public static void renderTooltip (
    GuiGraphics g,
    List<Component> tooltip,
    int mouseX,
    int mouseY
  ) {
    g.renderTooltip(
      Minecraft.getInstance().font,
      tooltip,
      Optional.empty(),
      mouseX,
      mouseY
    );
  }

  public static void renderTooltip (
    GuiGraphics g,
    List<Component> tooltip,
    TooltipComponent extraComponent,
    int mouseX,
    int mouseY
  ) {
    g.renderTooltip(
      Minecraft.getInstance().font,
      tooltip,
      Optional.of(extraComponent),
      mouseX,
      mouseY
    );
  }

  public static void renderTooltip (
    GuiGraphics g,
    ItemStack stack,
    int mouseX,
    int mouseY
  ) {
    g.renderTooltip(
      Minecraft.getInstance().font,
      stack,
      mouseX,
      mouseY
    );
  }

  public static void renderComplexTooltip (
    GuiGraphics g,
    List<Either<Component, TooltipComponent>> elements,
    int mouseX,
    int mouseY
  ) {
    var font = Minecraft.getInstance().font;

    List<ClientTooltipComponent> components = new ArrayList<>();

    for (var element : elements) {
      element.ifLeft(txt -> font.split(txt, MAX_TOOLTIP_TEXT_WIDTH).stream()
        .map(ClientTooltipComponent::create)
        .forEach(components::add)
      );

      element.ifRight(
        comp -> components.add(ClientTooltipComponent.create(comp))
      );
    }

    if (components.isEmpty()) return;

    g.renderTooltipInternal(
      font,
      components,
      mouseX, mouseY,
      DefaultTooltipPositioner.INSTANCE
    );
  }

  /**
   * Draws the texture given in the bounds given, assuming that the texture's
   * size is exactly the same as the size of the bounds.
   * @param g The GuiGraphics object.
   * @param tex The id of the texture to draw.
   * @param bounds The portion of the screen to which to draw, assuming the
   *               texture's width and height match the width and height of
   *               said portion exactly.
   */
  public static void drawTexture (
    GuiGraphics g,
    ResourceLocation tex,
    Rect bounds
  ) {
    drawTexture(
      g,
      tex,
      bounds.left(), bounds.top(),
      bounds.width(), bounds.height()
    );
  }

  /**
   * Draws the texture given starting at the (left, top) point given in the screen.
   * @param g The GuiGraphics object.
   * @param tex The id of the texture to draw.
   * @param x The left position in the screen of the topleft corner.
   * @param y The top position in the screen of the topleft corner.
   * @param texWidth The texture's width.
   * @param texHeight The texture's height.
   */
  public static void drawTexture (
    GuiGraphics g,
    ResourceLocation tex,
    int x, int y,
    int texWidth, int texHeight
  ) {
    g.blit(
      tex,
      x, y,
      0, 0,
      texWidth, texHeight,
      texWidth, texHeight
    );
  }

  /**
   * Draws the texture given at the bounds given in the screen.
   * @param g The GuiGraphics object.
   * @param tex The id of the texture to draw.
   * @param bounds The portion of the screen to fill with this texture.
   * @param texWidth The texture's width.
   * @param texHeight The texture's height.
   */
  public static void drawTexture (
    GuiGraphics g,
    ResourceLocation tex,
    Rect bounds,
    int texWidth, int texHeight
  ) {
    g.blit(
      tex,
      bounds.left(), bounds.top(), bounds.width(), bounds.height(),
      0, 0,
      texWidth, texHeight,
      texWidth, texHeight
    );
  }

  /**
   * Draws the texture given (i.e. blit).
   * @param g The GuiGraphics object.
   * @param tex The id of the texture to draw.
   * @param bounds The portion of the screen to fill with the texture.
   * @param portionLeft The left-offset of the portion of the texture to blit.
   * @param portionTop The top-offset of the portion of the texture to blit.
   * @param portionWidth The width of the portion of the texture to blit.
   * @param portionHeight The height of the portion of the texture to blit.
   * @param texWidth The width of the entire texture image.
   * @param texHeight The height of the entire texture image.
   */
  public static void drawTexture (
    GuiGraphics g,
    ResourceLocation tex,
    Rect bounds,
    int portionLeft, int portionTop,
    int portionWidth, int portionHeight,
    int texWidth, int texHeight
  ) {
    drawTexture(
      g,
      tex,
      bounds.left(), bounds.top(),
      bounds.width(), bounds.height(),
      portionLeft, portionTop,
      portionWidth, portionHeight,
      texWidth, texHeight
    );
  }

  public static void drawTexture (
    GuiGraphics g,
    ResourceLocation tex,
    int srcX, int srcY,
    int srcWidth, int srcHeight,
    int dstX, int dstY,
    int dstWidth, int dstHeight,
    int texWidth, int texHeight
  ) {
    g.blit(
      tex,
      srcX, srcY,
      srcWidth, srcHeight,
      dstX, dstY,
      dstWidth, dstHeight,
      texWidth, texHeight
    );
  }

  public static void drawTexture (GuiGraphics g, Texture tex, Rect bounds) {
    g.blit(
      tex.id(),
      bounds.left(), bounds.top(),
      bounds.width(), bounds.height(),
      tex.left(), tex.top(),
      tex.width(), tex.height(),
      tex.textureWidth(), tex.textureHeight()
    );
  }

  public static void drawTexture (GuiGraphics g, Texture tex, Vec2 topLeft) {
    g.blit(
      tex.id(),
      topLeft.x(), topLeft.y(),
      tex.width(), tex.height(),
      tex.left(), tex.top(),
      tex.width(), tex.height(),
      tex.textureWidth(), tex.textureHeight()
    );
  }

  public static void drawTextureNineSliced (
    GuiGraphics g,
    StretchNineSliceTexture tex,
    Rect bounds
  ) {
    GuiDraw.drawTextureNineSliced(
      g,
      tex.id(),
      bounds,
      tex.x0(), tex.x1(), tex.x2(), tex.x3(),
      tex.y0(), tex.y1(), tex.y2(), tex.y3(),
      tex.textureWidth(), tex.textureHeight()
    );
  }

  /**
   * Draws the texture given as a nine-slice. This implementation always draws
   * exactly 9 textures (unlike GuiGraphics's blitNineSliced).
   * @param g The GuiGraphics object.
   * @param tex The id of the texture to draw.
   * @param bounds The portion of the screen to fill with the texture.
   * @param portionLeft The start of portion's left edge.
   * @param portionCenterX The start of the portion's center horizontally.
   * @param portionRight The start of the portion's right edge.
   * @param portionEndX The end of the portion's texture horizontally.
   * @param portionTop The start of the portion's top edge.
   * @param portionCenterY The start of the portion's center vertically.
   * @param portionBottom The start of the portion's bottom edge.
   * @param portionEndY The end of the portion's texture vertically.
   * @param texWidth The texture's width.
   * @param texHeight The texture's height.
   */
  public static void drawTextureNineSliced (
    GuiGraphics g,
    ResourceLocation tex,
    Rect bounds,
    int portionLeft, int portionCenterX, int portionRight, int portionEndX,
    int portionTop, int portionCenterY, int portionBottom, int portionEndY,
    int texWidth, int texHeight
  ) {
    int w0 = portionCenterX - portionLeft;
    int w1 = portionRight - portionCenterX;
    int w2 = portionEndX - portionRight;

    int h0 = portionCenterY - portionTop;
    int h1 = portionBottom - portionCenterY;
    int h2 = portionEndY - portionBottom;

    int centerWidth = bounds.width() - w0 - w2;
    int centerHeight = bounds.height() - h0 - h2;

    int x0 = bounds.left();
    int x1 = x0 + w0;
    int x2 = bounds.right() - w2;

    int y0 = bounds.top();
    int y1 = y0 + h0;
    int y2 = bounds.bottom() - h2;

    // Top left
    drawTexture(
      g, tex,
      x0, y0, w0, h0,
      portionLeft, portionTop, w0, h0,
      texWidth, texHeight
    );

    // Top
    drawTexture(
      g, tex,
      x1, y0, centerWidth, h0,
      portionCenterX, portionTop, w1, h0,
      texWidth, texHeight
    );

    // Top right
    drawTexture(
      g, tex,
      x2, y0, w2, h0,
      portionRight, portionTop, w2, h0,
      texWidth, texHeight
    );

    // Left
    drawTexture(
      g, tex,
      x0, y1, w0, centerHeight,
      portionLeft, portionCenterY, w0, h1,
      texWidth, texHeight
    );

    // Center
    drawTexture(
      g, tex,
      x1, y1, centerWidth, centerHeight,
      portionCenterX, portionCenterY, w1, h1,
      texWidth, texHeight
    );

    // Right
    drawTexture(
      g, tex,
      x2, y1, w2, centerHeight,
      portionRight, portionCenterY, w2, h1,
      texWidth, texHeight
    );

    // Bottom left
    drawTexture(
      g, tex,
      x0, y2, w0, h2,
      portionLeft, portionBottom, w0, h2,
      texWidth, texHeight
    );

    // Bottom
    drawTexture(
      g, tex,
      x1, y2, centerWidth, h2,
      portionCenterX, portionBottom, w1, h2,
      texWidth, texHeight
    );

    // Bottom right
    drawTexture(
      g, tex,
      x2, y2, w2, h2,
      portionRight, portionBottom, w2, h2,
      texWidth, texHeight
    );
  }

  public static void drawTiledTexture (
    GuiGraphics g,
    ResourceLocation tex,
    Rect rect,
    int tileWidth,
    int tileHeight,
    int texWidth,
    int texHeight
  ) {
    drawTiledTexture(
      g,
      tex,
      rect.left(), rect.top(), rect.right(), rect.bottom(),
      tileWidth, tileHeight,
      texWidth, texHeight
    );
  }

  public static void drawTiledTexture (
    GuiGraphics g,
    ResourceLocation tex,
    int minX,
    int minY,
    int maxX,
    int maxY,
    int tileWidth,
    int tileHeight,
    int texWidth,
    int texHeight
  ) {
    if (maxX <= minX || maxY <= minY) return;

    enableBlend();
    g.enableScissor(minX, minY, maxX, maxY);

    try {
      for (int dy = 0; dy < maxY - minY; dy += tileHeight) {
        for (int dx = 0; dx < maxX - minX; dx += tileWidth) {
          g.blit(
            tex,
            minX + dx, minY + dy,
            tileWidth, tileHeight,
            0f, 0f,
            texWidth, texHeight,
            texWidth, texHeight
          );
        }
      }
    }
    finally {
      g.disableScissor();
    }
  }

  public static void drawStringEllipsed (
    GuiGraphics g,
    Component text,
    int x, int y,
    int maxWidth,
    int color,
    boolean shadow
  ) {
    var font = Minecraft.getInstance().font;
    var formattedText = font.ellipsize(text, maxWidth);

    g.drawString(
      font,
      Language.getInstance().getVisualOrder(formattedText),
      x, y,
      color,
      shadow
    );
  }

  public static void drawStringEllipsed (
    GuiGraphics g,
    String text,
    int x, int y,
    int maxWidth,
    int color,
    boolean shadow
  ) {
    GuiDraw.drawStringEllipsed(
      g, Component.literal(text), x, y, maxWidth, color, shadow
    );
  }

  public static void drawStringEllipsed (
    GuiGraphics g, Component text, int x, int y, int maxWidth, boolean shadow
  ) {
    GuiDraw.drawStringEllipsed(
      g, text, x, y, maxWidth, DEFAULT_TEXT_COL, shadow
    );
  }

  public static void drawStringEllipsed (
    GuiGraphics g, String text, int x, int y, int maxWidth, boolean shadow
  ) {
    GuiDraw.drawStringEllipsed(
      g, text, x, y, maxWidth, DEFAULT_TEXT_COL, shadow
    );
  }
}
