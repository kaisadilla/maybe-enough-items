package dev.azariadev.mei.util;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

public final /*static*/ class GuiDraw {
  private GuiDraw () {}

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

  public static void drawBorder (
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

  public static void renderItem (GuiGraphics g, ItemStack stack, int x, int y) {
    g.renderItem(stack, x, y);
    g.renderItemDecorations(Minecraft.getInstance().font, stack, x, y);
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
    GuiGraphics g, ItemStack stack, int mouseX, int mouseY
  ) {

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
