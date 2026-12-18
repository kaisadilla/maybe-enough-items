package dev.azariadev.mei.api.gui.tooltip;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.MeiSlot;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.util.Math2;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class ClientItemGridTooltip implements ClientTooltipComponent {
  private final static int SLOT_SIZE = MeiSlot.ITEM_SIZE + 2;

  private final static int MAX_COLUMNS = 7;
  private final static int MAX_ROWS = 7;

  private final static int TEX_ELLIPSIS_X = 0;
  private final static int TEX_ELLIPSIS_Y = 80;
  private final static int TEX_ELLIPSIS_WIDTH = 16;
  private final static int TEX_ELLIPSIS_HEIGHT = 16;
  private static final int TEX_SIZE = 256;

  private static final ResourceLocation TEX_ELLIPSIS =
    P.getId("mei", "textures/gui/widgets.png");

  private final List<ItemStack> _items;
  private final int _cols;
  private final int _rows;

  public ClientItemGridTooltip (ItemGridTooltip tooltip) {
    _items = tooltip.items();
    _cols = Math.min(MAX_COLUMNS, _items.size());
    _rows = Math.min(MAX_ROWS, Math2.groups(MAX_COLUMNS, _items.size()));
  }

  @Override
  public int getHeight () {
    return SLOT_SIZE * _rows;
  }

  @Override
  public int getWidth (Font font) {
    return SLOT_SIZE * _cols;
  }

  @Override
  public void renderImage (@NonNull Font font, int x, int y, GuiGraphics g) {
    for (int i = 0; i < _items.size(); i++) {
      int col = i % _cols;
      int row = i / _cols;

      int itemX = x + (col * SLOT_SIZE);
      int itemY = y + (row * SLOT_SIZE);

      // If this is the last slot available to render items, yet this isn't the
      // last item in the tag, render an ellipsis instead.
      if (
        row == MAX_ROWS - 1 && col == MAX_COLUMNS - 1 && i < _items.size() - 1
      ) {
        GuiDraw.drawTexture(
          g,
          TEX_ELLIPSIS,
          itemX, itemY,
          TEX_ELLIPSIS_WIDTH, TEX_ELLIPSIS_HEIGHT,
          TEX_ELLIPSIS_X, TEX_ELLIPSIS_Y,
          TEX_ELLIPSIS_WIDTH, TEX_ELLIPSIS_HEIGHT,
          TEX_SIZE, TEX_SIZE
        );
        break;
      }
      else {
        g.renderFakeItem(_items.get(i), itemX, itemY);
      }
    }
  }
}
