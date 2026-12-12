package dev.azariadev.mei.api.gui.components;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.List;

public interface Renderable {
  /**
   * A renderable that doesn't draw anything. Can be used as placeholders for
   * fields that may or may not contain renderables.
   */
  Renderable EMPTY = (g, ctx) -> {};

  void render (GuiGraphics g, RenderContext ctx);

  /**
   * Returns the tooltip to render this frame. If no tooltip should be rendered,
   * this returns an empty list.
   * @param mouseX The position of the mouse relative to this component.
   * @param mouseY The position of the mouse relative to this component.
   */
  default List<Component> getTooltip (int mouseX, int mouseY) {
    return List.of();
  }
}
