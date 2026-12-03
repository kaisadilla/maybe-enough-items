package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.atlas.AtlasEntry;
import dev.azariadev.mei.atlas.AtlasItem;
import dev.azariadev.mei.exceptions.UnreachableError;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class ItemGrid
  extends AbstractContainerEventHandler
  implements Renderable
{
  private static final ResourceLocation GRID_TEXTURE =
    ResourceLocation.fromNamespaceAndPath("mei", "textures/gui/grid.png");

  private int _rows = 0;
  private int _columns = 0;

  private Rect _box = Rect.EMPTY;
  private List<ItemSlot> _slots = new ArrayList<>();

  public void update (List<AtlasEntry> entries) {
    _slots.clear();

    int gridX = _box.left();
    int gridY = _box.top();

    for (int i = 0; i < entries.size(); i++) {
      int col = i % _columns;
      int row = i / _columns;
      if (row >= _rows) break;

      var entry = entries.get(i);

      AtlasItem it;
      if (entry instanceof AtlasEntry.Item itemEntry) {
        it = itemEntry.item();
      }
      else if (entry instanceof AtlasEntry.Group groupEntry) {
        // TODO: Temporary.
        var items = groupEntry.group().getItems();
        if (items.size() <= 0) continue;
        it = items.get(0);
      }
      else throw new UnreachableError(AtlasEntry.class);

      int itemX = gridX + (col * ItemAtlas.SLOT_SIZE);
      int itemY = gridY + (row * ItemAtlas.SLOT_SIZE);

      _slots.add(new ItemSlot(
        new Rect(
          itemX,
          itemY,
          itemX + ItemAtlas.SLOT_SIZE,
          itemY + ItemAtlas.SLOT_SIZE
        ),
        it
      ));
    }
  }

  public void moveTo (Rect box) {
    _rows = ((box.bottom() - box.top()) / ItemAtlas.SLOT_SIZE);
    int rowsHeight = _rows * ItemAtlas.SLOT_SIZE;

    _columns = Config.atlasColumns();

    // A new box whose height matches a multiple of SLOT_SIZE.
    var realBox = new Rect(
      box.left(), box.top(), box.right(), box.top() + rowsHeight
    );

    _box = realBox;
  }

  /**
   * Returns the amount of rows this grid currently renders.
   */
  public int getRows () {
    return _rows;
  }

  /**
   * Returns the amount of columns this grid currently renders.
   */
  public int getColumns () {
    return _columns;
  }

  /**
   * Returns the amount of slots this grid currently renders.
   */
  public int getSlots () {
    return _rows * _columns;
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    GuiDraw.drawTiledTexture(
      g,
      GRID_TEXTURE,
      _box,
      ItemAtlas.SLOT_SIZE * 2, ItemAtlas.SLOT_SIZE * 2,
      2, 2
    );

    for (var slot : _slots) {
      slot.render(g, mouseX, mouseY, partialTick);
    }
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of();
  }
}
