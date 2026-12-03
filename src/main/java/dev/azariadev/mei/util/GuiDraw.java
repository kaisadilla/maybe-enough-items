package dev.azariadev.mei.util;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final /*static*/ class GuiDraw {
  private GuiDraw () {}

  public static void fill (GuiGraphics g, Rect rect, int color) {
    g.fill(rect.left(), rect.top(), rect.right(), rect.bottom(), color);
  }

  public static void drawBorder (
    GuiGraphics g, Rect rect, int color, int thickness
  ) {
    // Top
    g.fill(
      rect.left(),
      rect.top(),
      rect.right(),
      rect.top() + thickness,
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

    // Left
    g.fill(
      rect.left(),
      rect.top() + thickness,
      rect.left() + thickness,
      rect.bottom() - thickness,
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
  }

  public static void enableBlend () {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
  }

  public static void renderItem (GuiGraphics g, ItemStack stack, int x, int y) {
    g.renderItem(stack, x, y);
    g.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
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
}
