package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.api.exceptions.UnreachableError;
import dev.azariadev.mei.api.gui.Box;
import dev.azariadev.mei.api.gui.Renderable;
import dev.azariadev.mei.gui.components.MeiSlot;
import dev.azariadev.mei.port.GuiDraw;
import dev.azariadev.mei.screen.InfoScreen;
import dev.azariadev.mei.types.LookupMode;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.Helpers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ItemGrid extends Box {
  record GroupBoundary (int startCol, int startRow, int endCol, int endRow) {}

  private int _rows = 0;
  private int _columns = 0;

  private @Nullable IntConsumer _expandGroupHandler = null;
  private @Nullable IntConsumer _collapseGroupHandler = null;


  private final List<ItemSlot> _slotInfo = new ArrayList<>();
  private final List<MeiSlot> _slots = new ArrayList<>();
  private final List<Renderable> _background = new ArrayList<>();

  private final List<Renderable> _renderables = new ArrayList<>();

  public ItemGrid () {
    setHideOverflow(false);
  }

  public void setExpandGroupHandler (@Nullable IntConsumer onExpandGroup) {
    _expandGroupHandler = onExpandGroup;
  }

  public void setCollapseGroupHandler (@Nullable IntConsumer onCollapseGroup) {
    _collapseGroupHandler = onCollapseGroup;
  }

  public void update (List<GridEntry> entries) {
    _slotInfo.clear();

    for (int i = 0; i < entries.size(); i++) {
      int col = i % _columns;
      int row = i / _columns;
      if (row >= _rows) break;

      var entry = entries.get(i);

      int itemX = col * ItemAtlas.SLOT_SIZE;
      int itemY = row * ItemAtlas.SLOT_SIZE;

      _slotInfo.add(new ItemSlot(
        new Rect(
          itemX,
          itemY,
          itemX + ItemAtlas.SLOT_SIZE,
          itemY + ItemAtlas.SLOT_SIZE
        ),
        entry,
        () -> handleClickSlot(entry)
      ));
    }

    buildSlots();
    buildBackgroundRenderables();

    _renderables.clear();
    _renderables.addAll(_background);
    _renderables.addAll(_slots);
  }

  private void buildSlots () {
    _slots.clear();

    for (int row = 0; row < _rows; row++) {
      final int y = row * ItemAtlas.SLOT_SIZE;

      for (int col = 0; col < _columns; col++) {
        final int x = col * ItemAtlas.SLOT_SIZE;

        var slot = getSlotAt(col, row);
        if (slot == null) continue;

        _slots.add(slot.buildMeiSlot(
          idx -> {
            if (_expandGroupHandler != null) _expandGroupHandler.accept(idx);
          },
          idx -> {
            if (_collapseGroupHandler != null) _collapseGroupHandler.accept(idx);
          }
        ));
      }
    }
  }

  public void moveTo (Rect box) {
    _rows = ((box.bottom() - box.top()) / ItemAtlas.SLOT_SIZE);
    int rowsHeight = _rows * ItemAtlas.SLOT_SIZE;

    _columns = Config.atlasColumns();

    // A new box whose height matches a multiple of SLOT_SIZE.
    super.moveTo(new Rect(
      box.left(), box.top(), box.right(), box.top() + rowsHeight
    ));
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

  /**
   * Rebuilds the list of renderables that compose the background of the item
   * grid.
   */
  private void buildBackgroundRenderables () {
    // TODO: We don't need to do this every render.
    class GroupTracker {
      int _groupId = -1;
      int _startCol = -1;
      int _startRow = -1;
      int _endCol = -1;
      int _endRow = -1;

      final List<GroupBoundary> groups = new ArrayList<>();

      void flush () {
        if (_groupId == -1) return;

        groups.add(new GroupBoundary(_startCol, _startRow, _endCol, _endRow));
        _groupId = -1;
        _startCol = _startRow = _endCol = _endRow = -1;
      }

      void process (int groupId, int col, int row) {
        if (_groupId != -1 && _groupId != groupId) flush();

        if (_groupId == -1) {
          _groupId = groupId;
          _startCol = col;
          _startRow = row;
        }

        _endCol = col;
        _endRow = row;
      }
    }

    _background.clear();

    var tracker = new GroupTracker();

    for (int row = 0; row < _rows; row++) {
      final int y = row * ItemAtlas.SLOT_SIZE;

      for (int col = 0; col < _columns; col++) {
        final int x = col * ItemAtlas.SLOT_SIZE;

        var slot = getSlotAt(col, row);

        // Slots that are empty or belong to independent items.
        if (slot == null || slot.getEntry() instanceof GridEntry.Item) {
          tracker.flush();

          int color = ((col + row) & 1) == 0
            ? ItemAtlas.ITEM_GRID_EVEN_BG_COL
            : ItemAtlas.ITEM_GRID_ODD_BG_COL;

          _background.add((g, ctx) -> g.fill(
            x, y, x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE, color
          ));
        }
        // Slots that contain items belonging to an expanded group.
        else if (slot.getEntry() instanceof GridEntry.GroupItem groupItem) {
          tracker.process(groupItem.groupIndex(), col, row);

          _background.add((g, ctx) -> g.fill(
            x, y,
            x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE,
            ItemAtlas.ITEM_GRID_GROUP_BG_COL
          ));
        }
        // Slots that contain items belonging to a collapsed group
        else if (slot.getEntry() instanceof GridEntry.CollapsedGroup) {
          tracker.flush();

          _background.add((g, ctx) -> g.fill(
            x, y,
            x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE,
            ItemAtlas.ITEM_GRID_GROUP_BG_COL
          ));
        }
        else throw new UnreachableError(GridEntry.class);
      }
    }

    for (var group : tracker.groups) {
      _background.add(buildGroupBackgroundRenderable(group));
    }
  }

  private Renderable buildGroupBackgroundRenderable (GroupBoundary group) {
    int size = ItemAtlas.SLOT_SIZE;

    // If the group spans a single row, its shape is just a rectangle.
    if (group.startRow == group.endRow) {
      final int left = group.startCol * size;
      final int top = group.startRow * size;
      final int right = (group.endCol * size) + size;
      final int bottom = (group.endRow * size) + size;

      return (g, ctx) -> GuiDraw.drawSquare(
        g,
        new Rect(left, top, right, bottom),
        ItemAtlas.ITEM_GRID_GROUP_BORDER_COL,
        1
      );
    }

    // This group spans exactly two rows, but the bubbles they form in each row
    // don't touch, so its shape is two independent rectangles.
    if (group.startRow == group.endRow - 1 && group.startCol >= group.endCol) {
      final var rect1 = new Rect(
        group.startCol * size,
        group.startRow * size,
        _columns * size,
        (group.startRow * size) + size
      );
      final var rect2 = new Rect(
        0,
        group.endRow * size,
        (group.endCol * size) + size,
        (group.endRow * size) + size
      );

      return (g, ctx) -> {
        GuiDraw.drawSquare(g, rect1, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL, 1);
        GuiDraw.drawSquare(g, rect2, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL, 1);
      };
    }

    // In all other cases, the group always has the same shape:
    //      _____
    //  ___|    |
    // |   _____| <-- any number of full rows, including 0 full rows.
    // |__|
    // The first line we draw is the one at the left of the first row, and then
    // we go clockwise. To avoid drawing corners twice, in each line we draw
    // the corner pixel that is at the start of said line (if we conceive start
    // and end to go in the direction we are drawing) and never the pixel at the
    // end of the line we are drawing. This means we draw like this:
    // [111][2]
    // [0]  [2]
    // [0]  [2]
    // [0][333]
    // Note: there's apparent edge cases when the first or last slot lay at the
    // start or end of their row, but these cases are equivalent to this shape
    // and thus are drawn properly without any extra code.

    final int x1 = 0; // leftmost vertical line
    final int x2 = group.startCol * size; // vertical line at the left of the first slot.
    final int x3 = (group.endCol * size) + size; // vertical line at the right of the last slot.
    final int x4 = _columns * size; // rightmost vertical line
    final int y1 = group.startRow * size; // horizontal line at the top of the first row.
    final int y2 = (group.startRow + 1) * size; // horizontal line at the top of the row below the first row.
    final int y3 = ((group.endRow - 1) * size) + size; // horizontal line at the bottom of the row above the last one.
    final int y4 = (group.endRow * size) + size; // horizontal line at the bottom of the last row.

    return (g, ctx) -> {
      g.fill(x2, y1 + 1, x2 + 1, y2 + 1, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x2, y1, x4 - 1, y1 + 1, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x4 - 1, y1, x4, y3 - 1, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x4, y3 - 1, x3 - 1, y3, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x3 - 1, y3, x3, y4, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x3 - 1, y4 - 1, x1, y4, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x1, y4 - 1, x1 + 1, y2, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
      g.fill(x1 + 1, y2, x2, y2 + 1, ItemAtlas.ITEM_GRID_GROUP_BORDER_COL);
    };
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _slots;
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  private @Nullable ItemSlot getSlotAt (int col, int row) {
    int idx = (row * _columns) + col;
    if (idx >= _slotInfo.size()) return null;

    return _slotInfo.get(idx);
  }

  private void handleClickSlot (GridEntry entry) {
    if (Screen.hasAltDown()) {
      if (entry instanceof GridEntry.CollapsedGroup collapsed) {
        Helpers.playClickSound();
        if (_expandGroupHandler != null) {
          _expandGroupHandler.accept(collapsed.groupIndex());
        }
      }
      else if (entry instanceof GridEntry.GroupItem groupItem) {
        Helpers.playClickSound();
        if (_collapseGroupHandler != null) {
          _collapseGroupHandler.accept(groupItem.groupIndex());
        }
      }
    }
    else {
      @Nullable ItemStack stack = null;

      if (entry instanceof GridEntry.Item it) {
        stack = it.item().getStack();
      }
      else if (entry instanceof GridEntry.GroupItem it) {
        stack = it.item().getStack();
      }

      if (stack != null) {
        var entries = Mei.provider().getEntries(stack, LookupMode.USING); // TODO: Change

        if (!entries.isEmpty()) {
          var screen = Minecraft.getInstance().screen;

          if (screen instanceof InfoScreen infoScreen) {
            infoScreen.update(entries);
          }
          else {
            Minecraft.getInstance().setScreen(new InfoScreen(screen, entries));
          }
        }
      }
    }
  }
}
