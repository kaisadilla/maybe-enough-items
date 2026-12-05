package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.types.TabBarStyle;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;

public class Tab extends AbstractWidget {
  private final Rect _box;

  private final AtlasTab _tab;
  private final Runnable _onSelect;

  private boolean _isSelected = false;
  private boolean _isEmpty = false;

  public Tab (Rect box, AtlasTab tab, Runnable onSelect) {
    super(
      box.left(), box.top(), box.width(), box.height(),
      tab.displayName()
    );

    _box = box;
    _tab = tab;
    _onSelect = onSelect;

    if (Config.tabBarStyle() == TabBarStyle.CELLS) {
      setTooltip(Tooltip.create(
        _tab.displayName().copy().withStyle(ChatFormatting.BLUE))
      );
    }
  }

  public void setEmpty (boolean isEmpty) {
    _isEmpty = isEmpty;
  }

  public void setSelected (boolean selected) {
    _isSelected = selected;
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    int bgColor = _isSelected ? 0x40ffffff
      : isHovered ? 0x20ffffff
      : _isEmpty ? 0x40000000
      : 0x10ffffff;

    GuiDraw.fill(g, _box, bgColor);

    if (_isEmpty) {
      GuiDraw.withTint(g, 0.3f, 0.3f, 0.3f, 1f, () -> {
        GuiDraw.renderItem(g, _tab.icon(), _box.left() + 5, _box.top() + 5);
      });
    }
    else {
      GuiDraw.renderItem(g, _tab.icon(), _box.left() + 5, _box.top() + 5);
    }
  }

  @Override
  public void onClick (double x, double y) {
    _onSelect.run();
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
