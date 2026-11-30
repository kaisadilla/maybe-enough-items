package dev.azariadev.mei.graphics;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.GuiGraphics;

public class GuiDrawer extends GuiGraphics {

  public GuiDrawer (GuiGraphics graphics) {
    super(graphics.minecraft, graphics.bufferSource());
  }

  //public int drawString (Font font, String text, int x, int y, int color) {
  //  var width = super.drawString(font, text, x, y, color);
  //
  //  enableBlend();
  //
  //  return width;
  //}

  public void fill (Rect rect, int color) {
    fill(rect.left(), rect.top(), rect.right(), rect.bottom(), color);
  }

  public void enableBlend () {
    RenderSystem.enableBlend();
    RenderSystem.defaultBlendFunc();
  }
}
