package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class Tab extends AbstractWidget {
  private final Rect _box;
  private final ItemStack _icon;
  private final Runnable _onSelect;

  private boolean _selected = false;

  public Tab (Rect box, AtlasTab tab, Runnable onSelect) {
    super(
      box.left(), box.top(), box.width(), box.height(),
      Component.translatable("pending")
    );

    _box = box;
    _icon = tab.getIcon();
    _onSelect = onSelect;
  }

  public void setSelected (boolean selected) {
    _selected = selected;
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    int bgColor = _selected ? 0x40ffffff
      : isHovered ? 0x20ffffff
      : 0x10ffffff;

    GuiDraw.fill(g, _box, bgColor);
    GuiDraw.renderItem(g, _icon, _box.left() + 5, _box.top() + 5);
  }

  @Override
  public void onClick (double x, double y) {
    _onSelect.run();
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
