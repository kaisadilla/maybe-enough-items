package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.textures.Texture;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.client.gui.GuiGraphics;

public final /*static*/ class Renderables {
  private Renderables () {}

  private static final Texture TEX_SLOT = new Texture(
    P.getId("mei", "textures/gui/widgets.png"), 0, 0, 18, 18, 256, 256
  );

  public static Renderable slotBackground (Vec2 at) {
    return (g, ctx) -> drawSlotBackground(g, ctx, at);
  }

  public static void drawSlotBackground (
    GuiGraphics g, RenderContext ctx, Vec2 at
  ) {
    GuiDraw.drawTexture(
      g,
      TEX_SLOT,
      at.asTopLeft(MeiSlot.DEFAULT_SLOT_SIZE, MeiSlot.DEFAULT_SLOT_SIZE)
    );
  }
}
