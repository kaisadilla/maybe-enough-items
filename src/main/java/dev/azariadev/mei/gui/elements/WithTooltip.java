package dev.azariadev.mei.gui.elements;

import net.minecraft.network.chat.Component;

import java.util.List;

public interface WithTooltip {
  /**
   * Returns the tooltip to render this frame. If no tooltip should be rendered,
   * this returns an empty list.
   * @param mouseX The position of the mouse relative to this component.
   * @param mouseY The position of the mouse relative to this component.
   */
  List<Component> getTooltip (int mouseX, int mouseY);
}
