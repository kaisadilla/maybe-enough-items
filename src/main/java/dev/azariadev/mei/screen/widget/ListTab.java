package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public class ListTab extends Tab {
  public ListTab (Rect box, AtlasTab tab, Runnable onSelect) {
    super(box, tab, onSelect);
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    int bgColor = isSelected() ? 0x40ffffff
      : isHovered ? 0x20ffffff
      : isEmpty() ? 0x40000000
      : 0x10ffffff;

    GuiDraw.fill(g, bounds(), bgColor);

    if (isEmpty()) {
      GuiDraw.withTint(g, 0.3f, 0.3f, 0.3f, 1f, () -> {
        GuiDraw.renderItem(
          g, tab().icon(), bounds().left() + 1, bounds().top()
        );
      });
    }
    else {
      GuiDraw.renderItem(
        g, tab().icon(), bounds().left() + 1, bounds().top()
      );
    }

    var font = Minecraft.getInstance().font;

    g.drawString(
      font,
      tab().displayName(),
      bounds().left() + ItemAtlas.TAB_LIST_TAB_HEIGHT + 4,
      bounds().textVerticalCenter(font) + 2,
      isEmpty() ? 0xff808080 : 0xffffffff
    );
  }
}
