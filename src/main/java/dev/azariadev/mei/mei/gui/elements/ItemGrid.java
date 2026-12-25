package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.exceptions.UnreachableError;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class ItemGrid extends Box {
  record GroupBoundary (int startCol, int startRow, int endCol, int endRow) {}

  private final Layout _layout = Layout.DEFAULT;

  private int _rows = 0;
  private int _columns = 0;

  private @Nullable IntConsumer _expandGroupHandler = null;
  private @Nullable IntConsumer _collapseGroupHandler = null;

  private final List<SlotInfo> _slotInfo = new ArrayList<>();
  private final List<MeiSlot> _slots = new ArrayList<>();
  private Renderable _background = (g, ctx) -> {};

  private final List<Renderable> _renderables = new ArrayList<>();

  public Layout layout () {
    return _layout;
  }

  public void setExpandGroupHandler (@Nullable IntConsumer onExpandGroup) {
    _expandGroupHandler = onExpandGroup;
  }

  public void setCollapseGroupHandler (@Nullable IntConsumer onCollapseGroup) {
    _collapseGroupHandler = onCollapseGroup;
  }

  public void updateInfo (List<GridEntry> entries) {
    _slotInfo.clear();

    for (int i = 0; i < entries.size(); i++) {
      int col = i % _columns;
      int row = i / _columns;
      if (row >= _rows) break;

      var entry = entries.get(i);

      int itemX = col * ItemAtlas.SLOT_SIZE;
      int itemY = row * ItemAtlas.SLOT_SIZE;

      _slotInfo.add(new SlotInfo(
        new Rect(
          itemX, itemY, itemX + ItemAtlas.SLOT_SIZE, itemY + ItemAtlas.SLOT_SIZE
        ),
        entry
      ));
    }

    buildSlots();
    buildBackgroundRenderable();

    _renderables.clear();
    _renderables.add(_background);
    _renderables.addAll(_slots);
  }

  private void buildSlots () {
    _slots.clear();

    for (int row = 0; row < _rows; row++) {
      for (int col = 0; col < _columns; col++) {
        var slot = getSlotInfoAt(col, row);
        if (slot == null) continue;

        _slots.add(slot.buildMeiSlot(
          idx -> {
            if (_expandGroupHandler != null) {
              _expandGroupHandler.accept(idx);
            }
          },
          idx -> {
            if (_collapseGroupHandler != null) {
              _collapseGroupHandler.accept(idx);
            }
          }
        ));
      }
    }
  }

  public void moveTo (Rect box) {
    _rows = ((box.bottom() - box.top()) / ItemAtlas.SLOT_SIZE);
    int rowsHeight = _rows * ItemAtlas.SLOT_SIZE;

    _columns = Math.min(box.width() / _layout.slotSize, Config.atlasColumns());

    // A new box whose height matches a multiple of SLOT_SIZE.
    super.moveTo(new Rect(
      box.left(), box.top(), box.right(), box.top() + rowsHeight
    ));
  }

  /**
   * Returns the amount of rows this grid currently renders.
   */
  public int rows () {
    return _rows;
  }

  /**
   * Returns the amount of columns this grid currently renders.
   */
  public int columns () {
    return _columns;
  }

  /**
   * Returns the amount of slots this grid currently renders.
   */
  public int getSlots () {
    return _rows * _columns;
  }

  /**
   * Rebuilds the renderable that draws the background.
   */
  private void buildBackgroundRenderable () {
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

    List<Consumer<GuiGraphics>> calls = new ArrayList<>();

    var tracker = new GroupTracker();

    for (int row = 0; row < _rows; row++) {
      final int y = row * ItemAtlas.SLOT_SIZE;

      for (int col = 0; col < _columns; col++) {
        final int x = col * ItemAtlas.SLOT_SIZE;

        var slot = getSlotInfoAt(col, row);

        // Slots that are empty or belong to independent items.
        if (slot == null || slot.getEntry() instanceof GridEntry.Item) {
          tracker.flush();

          int color = ((col + row) & 1) == 0
            ? ItemAtlas.ITEM_GRID_EVEN_BG_COL
            : ItemAtlas.ITEM_GRID_ODD_BG_COL;

          calls.add(g -> g.fill(
            x, y, x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE, color
          ));
        }
        // Slots that contain items belonging to an expanded group.
        else if (slot.getEntry() instanceof GridEntry.GroupItem groupItem) {
          tracker.process(groupItem.groupIndex(), col, row);

          calls.add(g -> g.fill(
            x, y,
            x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE,
            ItemAtlas.ITEM_GRID_GROUP_BG_COL
          ));
        }
        // Slots that contain items belonging to a collapsed group
        else if (slot.getEntry() instanceof GridEntry.CollapsedGroup) {
          tracker.flush();

          calls.add(g -> g.fill(
            x, y,
            x + ItemAtlas.SLOT_SIZE, y + ItemAtlas.SLOT_SIZE,
            ItemAtlas.ITEM_GRID_GROUP_BG_COL
          ));
        }
        else throw new UnreachableError(GridEntry.class);
      }
    }

    tracker.flush();

    for (var group : tracker.groups) {
      calls.add(buildGroupBackgroundCallback(group));
    }

    // The background's renderable just calls each call we've created.
    _background = (g, ctx) -> {
      for (var call : calls) call.accept(g);
    };
  }

  /**
   * Returns a callback that draws the background for the group given.
   */
  private Consumer<GuiGraphics> buildGroupBackgroundCallback (
    GroupBoundary group
  ) {
    int size = ItemAtlas.SLOT_SIZE;

    // If the group spans a single row, its shape is just a rectangle.
    if (group.startRow == group.endRow) {
      final int left = group.startCol * size;
      final int top = group.startRow * size;
      final int right = (group.endCol * size) + size;
      final int bottom = (group.endRow * size) + size;

      return g -> GuiDraw.drawSquare(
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

      return g -> {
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

    return g -> {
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

  private @Nullable SlotInfo getSlotInfoAt (int col, int row) {
    int idx = (row * _columns) + col;
    if (idx >= _slotInfo.size()) return null;

    return _slotInfo.get(idx);
  }

  private class SlotInfo {
    private Rect _bounds;
    private GridEntry _entry;

    public SlotInfo (Rect box, GridEntry entry) {
      _bounds = box;
      _entry = entry;
    }

    public GridEntry getEntry () {
      return _entry;
    }

    public MeiSlot buildMeiSlot (
      IntConsumer expandHandler, IntConsumer collapseHandler
    ) {
      MeiSlot slot;

      if (_entry instanceof GridEntry.Item itemEntry) {
        var stack = itemEntry.item().getStack();

        slot = new ItemMeiSlot(_bounds, stack);
      }
      else if (_entry instanceof GridEntry.GroupItem groupItemEntry) {
        var stack = groupItemEntry.item().getStack();

        slot = new ItemMeiSlot(_bounds, stack);

        slot.setClickHandler(btn -> {
          if (Screen.hasAltDown() && btn == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            collapseHandler.accept(groupItemEntry.groupIndex());
            return true;
          }

          return false;
        });

        slot.setTooltipSupplier(() -> {
          var tooltip = slot.getDefaultTooltip();

          tooltip.add(Component.empty());
          tooltip.add(P.withHotkeyInfoStyle(
            Component.translatable("mei.item_atlas.groups.collapse_tooltip")
          ));

          return tooltip;
        });
      }
      else if (_entry instanceof GridEntry.CollapsedGroup group) {
        slot = new AtlasGroupMeiSlot(_bounds, group.group());

        slot.setClickHandler(btn -> {
          if (Screen.hasAltDown() && btn == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            expandHandler.accept(group.groupIndex());
            return true;
          }

          return false;
        });

        slot.setTooltipSupplier(() -> MeiTooltip.simple(
          List.of(
            Component.translatable("mei.item_atlas.group.TODO"),
            P.withHotkeyInfoStyle(Component.translatable(
              "mei.item_atlas.groups.expand_tooltip",
              group.group().items().size()
            ))
          )
        ));
      }
      else throw new UnreachableError(GridEntry.class);

      slot.setBackgroundPadding(0);
      return slot;
    }
  }  /**
   * @param slotSize The size of each item slot in the panel.
   */
  public record Layout (
      int slotSize
    ) {
    private static final int SLOT_SIZE = MeiSlot.DEFAULT_SLOT_SIZE;

    public static final Layout DEFAULT = new Layout(
      SLOT_SIZE
    );
  }
}
