package dev.azariadev.mei.gui.elements;

import net.minecraft.client.gui.GuiGraphics;

public interface WithTooltip {
  void renderTooltip (GuiGraphics g, int mouseX, int mouseY, float partialTick);
}
