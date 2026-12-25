package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.RenderContext;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class ListTab extends ItemAtlasTab {
  public ListTab (Rect box, AtlasTab tab, Runnable onSelect) {
    super(box, tab, onSelect);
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
          g, tab().icon(), bounds().left() + 1, bounds().top()
        );
      });
    }
    else {
      GuiDraw.renderFakeItem(
        g, tab().icon(), bounds().left() + 1, bounds().top()
      );
    }

    var font = Minecraft.getInstance().font;

    g.drawString(
      font,
      tab().displayName(),
      bounds().left() + bounds().height() + 4,
      bounds().textVerticalCenter(font) + 2,
      isEmpty() ? 0xff808080 : 0xffffffff
    );

    if (isAtEdge()) g.setColor(1f, 1f, 1f, 1f);
  }
}
