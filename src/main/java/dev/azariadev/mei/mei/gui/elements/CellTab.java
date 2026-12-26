package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.RenderContext;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;

public class CellTab extends ItemAtlasTab {
  public CellTab (Rect box, AtlasTab tab, Runnable onSelect) {
    super(box, tab, onSelect);

    setTooltip(Tooltip.create(
      tab.displayName().copy().withStyle(ChatFormatting.BLUE))
    );
  }

  @Override
  protected void renderWidget (GuiGraphics g, RenderContext ctx) {
    int bgColor = isSelected() ? ItemAtlas.TAB_BG_SELECTED_COL
      : isHovered ? ItemAtlas.TAB_BG_HOVER_COL
      : isEmpty() ? ItemAtlas.TAB_BG_EMPTY_COL
      : ItemAtlas.TAB_BG_COL;

    if (isAtEdge()) g.setColor(1f, 1f, 1f, 0.25f);

    GuiDraw.fill(g, bounds(), bgColor);

    if (isEmpty()) {
      GuiDraw.withTint(g, 0.3f, 0.3f, 0.3f, 1f, () -> {
        GuiDraw.renderFakeItem(
          g, tab().icon(), bounds().left() + 5, bounds().top() + 5
        );
      });
    }
    else {
      GuiDraw.renderFakeItem(
        g, tab().icon(), bounds().left() + 5, bounds().top() + 5
      );
    }

    if (isAtEdge()) g.setColor(1f, 1f, 1f, 1f);
  }
}
