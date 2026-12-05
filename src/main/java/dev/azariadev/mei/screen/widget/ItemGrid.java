package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.exceptions.UnreachableError;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import dev.azariadev.mei.util.Helpers;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntConsumer;

public class ItemGrid
  extends AbstractContainerEventHandler
  implements Renderable
{
  record GroupBoundary (int startCol, int startRow, int endCol, int endRow) {}

  private static final int ODD_BG_COL = 0x208d8d8d; // = 0x2c3d3d3d;
  private static final int EVEN_BG_COL = 0x003d3d3d; // = 0x2c8d8d8d;

  private static final int GROUP_BG_COL = 0x30ffffff;
  private static final int GROUP_BORDER_COL = 0x40ffffff;

  private int _rows = 0;
  private int _columns = 0;

  private @Nullable IntConsumer _onExpandGroup = null;
  private @Nullable IntConsumer _onCollapseGroup = null;

  private Rect _box = Rect.EMPTY;
  private final List<ItemSlot> _slots = new ArrayList<>();

  public void setExpandGroupHandler (@Nullable IntConsumer onExpandGroup) {
    _onExpandGroup = onExpandGroup;
  }

  public void setCollapseGroupHandler (@Nullable IntConsumer onCollapseGroup) {
    _onCollapseGroup = onCollapseGroup;
  }

  public void update (List<GridEntry> entries) {
    _slots.clear();

    int gridX = _box.left();
    int gridY = _box.top();

    for (int i = 0; i < entries.size(); i++) {
      int col = i % _columns;
      int row = i / _columns;
      if (row >= _rows) break;

      var entry = entries.get(i);

      int itemX = gridX + (col * ItemAtlas.SLOT_SIZE);
      int itemY = gridY + (row * ItemAtlas.SLOT_SIZE);

      _slots.add(new ItemSlot(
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
  }

  public void moveTo (Rect box) {
    _rows = ((box.bottom() - box.top()) / ItemAtlas.SLOT_SIZE);
    int rowsHeight = _rows * ItemAtlas.SLOT_SIZE;

    _columns = Config.atlasColumns();

    // A new box whose height matches a multiple of SLOT_SIZE.
    _box = new Rect(
      box.left(), box.top(), box.right(), box.top() + rowsHeight
    );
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

    var tracker = new GroupTracker();

    for (int row = 0; row < _rows; row++) {
      for (int col = 0; col < _columns; col++) {
        int x = _box.left() + (col * ItemAtlas.SLOT_SIZE);
        int y = _box.top() + (row * ItemAtlas.SLOT_SIZE);

        var slotOpt = getSlotAt(col, row);

        if (
          slotOpt.isEmpty()
            || slotOpt.orElseThrow().getEntry() instanceof GridEntry.Item
        ) {
          tracker.flush();

          int color = ((col + row) & 1) == 0 ? EVEN_BG_COL : ODD_BG_COL;
          g.fill(x, y, x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE, color);
        }
        else if (
          slotOpt.orElseThrow().getEntry()
            instanceof GridEntry.GroupItem groupItem
        ) {
          tracker.process(groupItem.groupIndex(), col, row);

          g.fill(
            x, y, x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE, GROUP_BG_COL
          );
        }
        else if (
          slotOpt.orElseThrow().getEntry()
            instanceof GridEntry.CollapsedGroup collapsedGroup
        ) {
          tracker.flush();

          g.fill(
            x, y, x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE, GROUP_BG_COL
          );
        }
        else throw new UnreachableError(GridEntry.class);
      }
    }

    for (var group : tracker.groups) {
      drawGroupBackground(g, group);
    }

    //drawGroupsBackground(g);

    for (var slot : _slots) {
      slot.render(g, mouseX, mouseY, partialTick);
    }

    for (var slot : _slots) {
      slot.renderTooltip(g, mouseX, mouseY, partialTick);
    }
  }

  private void drawGroupBackground (GuiGraphics g, GroupBoundary group) {
    int size = ItemAtlas.SLOT_SIZE;

    // If the group spans a single row, its shape is just a rectangle.
    if (group.startRow == group.endRow) {
      int left = _box.left() + (group.startCol * size);
      int top = _box.top() + (group.startRow * size);
      int right = _box.left() + (group.endCol * size) + size;
      int bottom = _box.top() + (group.endRow * size) + size;

      GuiDraw.drawBorder(
        g, new Rect(left, top, right, bottom), GROUP_BORDER_COL, 1
      );
      return;
    }

    // This group spans exactly two rows, but the bubbles they form in each row
    // don't touch, so its shape is two independent rectangles.
    if (group.startRow == group.endRow - 1 && group.startCol >= group.endCol) {
      var rect1 = new Rect(
        _box.left() + (group.startCol * size),
        _box.top() + (group.startRow * size),
        _box.left() + (_columns * size),
        _box.top() + (group.startRow * size) + size
      );
      var rect2 = new Rect(
        _box.left(),
        _box.top() + (group.endRow * size),
        _box.left() + (group.endCol * size) + size,
        _box.top() + (group.endRow * size) + size
      );

      GuiDraw.drawBorder(g, rect1, GROUP_BORDER_COL, 1);
      GuiDraw.drawBorder(g, rect2, GROUP_BORDER_COL, 1);

      return;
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

    int x1 = _box.left(); // leftmost vertical line
    int x2 = _box.left() + (group.startCol * size); // vertical line at the left of the first slot.
    int x3 = _box.left() + (group.endCol * size) + size; // vertical line at the right of the last slot.
    int x4 = _box.left() + (_columns * size); // rightmost vertical line
    int y1 = _box.top() + (group.startRow * size); // horizontal line at the top of the first row.
    int y2 = _box.top() + ((group.startRow + 1) * size); // horizontal line at the top of the row below the first row.
    int y3 = _box.top() + ((group.endRow - 1) * size) + size; // horizontal line at the bottom of the row above the last one.
    int y4 = _box.top() + (group.endRow * size) + size; // horizontal line at the bottom of the last row.

    g.fill(x2, y1 + 1, x2 + 1, y2 + 1, GROUP_BORDER_COL);
    g.fill(x2, y1, x4 - 1, y1 + 1, GROUP_BORDER_COL);
    g.fill(x4 - 1, y1, x4, y3 - 1, GROUP_BORDER_COL);
    g.fill(x4, y3 - 1, x3 - 1, y3, GROUP_BORDER_COL);
    g.fill(x3 - 1, y3, x3, y4, GROUP_BORDER_COL);
    g.fill(x3 - 1, y4 - 1, x1, y4, GROUP_BORDER_COL);
    g.fill(x1, y4 - 1, x1 + 1, y2, GROUP_BORDER_COL);
    g.fill(x1 + 1, y2, x2, y2 + 1, GROUP_BORDER_COL);
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return _slots;
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _box.contains((int)x, (int)y);
  }

  private void drawGroupsBackground (GuiGraphics g) {
    for (int y = 0; y < _rows; y++) {
      for (int x = 0; x < _columns; x++) {
        var slotOpt = getSlotAt(x, y);
        if (slotOpt.isEmpty()) return;

        var slot = slotOpt.get();
        var entry = slot.getEntry();

        if (entry instanceof GridEntry.CollapsedGroup) {
          var box = slot.getBox();

          GuiDraw.fill(g, box, 0x20ffffff);
          GuiDraw.drawBorder(g, box, 0x40ffffff, 1);
        }
        else if (entry instanceof GridEntry.GroupItem groupItem) {
          var box = slot.getBox();

          GuiDraw.fill(g, box, GROUP_BG_COL);

          // Left
          if (!isSameGroup(groupItem, x - 1, y)) {
            g.fill(
              box.left(), box.top(), box.left() + 1, box.bottom(), GROUP_BORDER_COL
            );
          }
          // Top
          if (!isSameGroup(groupItem, x, y - 1)) {
            g.fill(
              box.left(), box.top(), box.right(), box.top() + 1, GROUP_BORDER_COL
            );
          }
          // Right
          if (!isSameGroup(groupItem, x + 1, y)) {
            g.fill(
              box.right() - 1, box.top(), box.right(), box.bottom(), GROUP_BORDER_COL
            );
          }
          // Bottom
          if (!isSameGroup(groupItem, x, y + 1)) {
            g.fill(
              box.left(), box.bottom() - 1, box.right(), box.bottom(), GROUP_BORDER_COL
            );
          }
        }
      }
    }
  }

  private Optional<ItemSlot> getSlotAt (int col, int row) {
    int idx = (row * _columns) + col;
    if (idx >= _slots.size()) return Optional.empty();

    return Optional.of(_slots.get(idx));
  }

  /**
   * Returns true if the entry at the slot given belongs to the same group as
   * the group item given. This method checks that row and col are within
   * boundaries and will return false if they aren't, or if there isn't any
   * slot at their position.
   */
  private boolean isSameGroup (GridEntry.GroupItem group, int col, int row) {
    if (col < 0 || col >= _columns || row < 0 || row >= _rows) return false;

    var opt = getSlotAt(col, row);
    if (opt.isEmpty()) return false;

    var slot = opt.orElseThrow();

    return slot.getEntry() instanceof GridEntry.GroupItem secondGroup
      && group.groupIndex() == secondGroup.groupIndex();
  }

  private void handleClickSlot (GridEntry entry) {
    if (Screen.hasAltDown()) {
      if (entry instanceof GridEntry.CollapsedGroup collapsed) {
        Helpers.playClickSound();
        if (_onExpandGroup != null) {
          _onExpandGroup.accept(collapsed.groupIndex());
        }
      }
      else if (entry instanceof GridEntry.GroupItem groupItem) {
        Helpers.playClickSound();
        if (_onCollapseGroup != null) {
          _onCollapseGroup.accept(groupItem.groupIndex());
        }
      }
    }
    else {
      System.out.println("Silent click.");
    }
  }
}
