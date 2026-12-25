package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.util.Math2;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ItemAtlasCellTabContainer extends ItemAtlasTabContainer {
  private final Layout _layout = Layout.DEFAULT;

  private final List<ItemAtlasTab> _tabs = new ArrayList<>();

  public ItemAtlasCellTabContainer (IntConsumer onSelectTab) {
    super(onSelectTab);
  }

  @Override
  public void setEmptyTabs (IntSet emptyTabs) {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setEmpty(emptyTabs.contains(i));
    }
  }

  @Override
  public int getMinimumWidth() {
    return _layout.cellSize;
  }

  @Override
  public int getTargetWidth() {
    var cols = Config.tabBarCellColumns();
    return (cols * _layout.cellSize) + ((cols - 1) * _layout.cellGap);
  }

  @Override
  public int getRequiredWidth (int availableWidth) {
    var min = getMinimumWidth();
    if (availableWidth < min) return min;

    var target = getTargetWidth();
    if (availableWidth >= target) return target;

    int size = _layout.cellSize;
    int gap = _layout.cellGap;

    int cols = Math.min(
      1 + Math.floorDiv(availableWidth - size, size + gap),
      Config.tabBarCellColumns()
    );

    return cols * _layout.cellSize() + (cols - 1) * _layout.cellGap;
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _tabs;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _tabs;
  }

  @Override
  protected void rebuild () {
    var data = data();

    _tabs.clear();

    if (data.isEmpty()) return;

    var boxWidth = bounds().width();
    int boxHeight = bounds().height();
    int cellSize = _layout.cellSize;
    int gap = _layout.cellGap;
    // The size of a cell if we count the gap to its right and bottom.
    int fullSize = cellSize + gap;

    int topOffset = 16; // TODO: Center

    int cols = Math.min(
      1 + ((boxWidth - cellSize) / (cellSize + gap)),
      Config.tabBarCellColumns()
    );
    // The maximum amount of rows we can see in the viewport. To make things
    // simpler, we do the calculation using the slightly smaller height odd
    // columns have available.
    int maxRowsInView = (boxHeight - topOffset - (fullSize / 2))
      / fullSize;
    if (maxRowsInView <= 0) return;

    // If we can fit all tabs in less columns than the one specified in the
    // config, we do so because it looks nicer.
    cols = Math.min(Math2.groups(maxRowsInView, data.size()), cols);
    if (cols <= 0) return;

    int startY = topOffset;
    for (int i = 0; i < data.size(); i++) {
      int col = i % cols;
      int row = i / cols;

      // we draw columns from right to left (the rightmost column is the first
      // one).
      int left = boxWidth - ((col + 1) * fullSize) + gap;
      int top = startY + (row * fullSize);
      // Odd columns are offset by half the size of a tab.
      if (col % 2 == 1) top += fullSize / 2;

      int right = left + cellSize;
      int bottom = top + cellSize;

      var tab = data.get(i);
      var idx = i;

      _tabs.add(new CellTab(
        new Rect(left, top, right, bottom),
        tab,
        () -> handleSelectTab(idx)
      ));
    }

    highlightActiveTab();
  }

  @Override
  protected boolean onMouseScrolled (double x, double y, double delta) {
    //if (delta > 0) prevOffset();
    //else if (delta < 0) nextOffset();

    // Consume the event, stopping its propagation.
    return true;
  }

  @Override
  protected void highlightActiveTab () {
    int offsettedActiveIdx = activeTabIdx();

    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setSelected(i == offsettedActiveIdx);
    }
  }

  /**
   * @param cellSize The size of one cell in the cell layout.
   * @param cellGap The gap between two cells in the cell layout.
   */
  public record Layout (
    int cellSize,
    int cellGap
  ) {
    private static final int CELL_SIZE = 26;
    private static final int CELL_GAP = 2;

    public static final Layout DEFAULT = new Layout(
      CELL_SIZE,
      CELL_GAP
    );
  }
}
