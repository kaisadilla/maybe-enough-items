package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.util.Math2;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ItemAtlasCellTabContainer extends ItemAtlasTabContainer {
  private final Layout _layout = Layout.DEFAULT;

  private final List<ItemAtlasTab> _tabs = new ArrayList<>();
  private final List<Integer> _tabIndices = new ArrayList<>();

  // Scroll state
  private int _rowOffset = 0;
  private int _totalRows = 0;
  private int _visibleRows = 0;

  public ItemAtlasCellTabContainer (IntConsumer onSelectTab) {
    super(onSelectTab);
  }

  @Override
  public void setEmptyTabs (IntSet emptyTabs) {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setEmpty(emptyTabs.contains(_tabIndices.get(i)));
    }
  }

  @Override
  public int getMinimumWidth() {
    return _layout.cellSize;
  }

  @Override
  public int getTargetWidth() {
    var cols = Config.tabBarCellColumns();
    return (cols * _layout.cellSize) + ((cols - 1) * _layout.gap);
  }

  @Override
  public int getRequiredWidth (int availableWidth) {
    var min = getMinimumWidth();
    if (availableWidth < min) return min;

    var target = getTargetWidth();
    if (availableWidth >= target) return target;

    int cols = getColumnCount(availableWidth);

    return cols * _layout.cellSize() + (cols - 1) * _layout.gap;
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
    _tabIndices.clear();
    _totalRows = 0;
    _visibleRows = 0;

    if (data.isEmpty()) return;

    var boxWidth = bounds().width();
    int cellSize = _layout.cellSize;
    int gap = _layout.gap;
    // The size of a cell if we count the gap to its right and bottom.
    int cellStride = cellSize + gap;

    int maxCols = getColumnCount(boxWidth);
    if (maxCols <= 0) return;

    // If we can fit all tabs in fewer columns than the one specified in the
    // config, we do so because it looks nicer.

    // Find the minimum number of columns we need to fit everything, because one
    // long column looks nicer than many short ones. Obviously if there isn't
    // enough space we just use all columns.
    int cols = maxCols;
    _visibleRows = getMaxVisibleRows(cols, cellSize, cellStride);

    for (int candidateCols = 1; candidateCols <= maxCols; candidateCols++) {
      int candidateRows = getMaxVisibleRows(
        candidateCols, cellSize, cellStride
      );

      if (candidateRows <= 0) continue;

      int requiredRows = Math2.groups(candidateCols, data.size());

      if (requiredRows <= candidateRows) {
        cols = candidateCols;
        _visibleRows = candidateRows;
        break;
      }
    }

    if (_visibleRows <= 0) return;

    _totalRows = Math2.groups(cols, data.size());

    _rowOffset = Mth.clamp(
      _rowOffset,
      0,
      Math.max(0, _totalRows - _visibleRows)
    );

    int startY = getStartY(_visibleRows, cols, cellSize, cellStride);

    if (_rowOffset > 0) {
      addCellRow(_rowOffset - 1, -1, cols, boxWidth, startY, cellStride, -1);
    }

    for (int row = 0; row < _visibleRows; row++) {
      int dataRow = _rowOffset + row;
      if (dataRow >= _totalRows) break;

      addCellRow(dataRow, row, cols, boxWidth, startY, cellStride, 0);
    }

    int nextRow = _rowOffset + _visibleRows;

    if (nextRow < _totalRows) {
      addCellRow(nextRow, _visibleRows, cols, boxWidth, startY, cellStride, 1);
    }

    highlightActiveTab();
  }

  /**
   * Adds a new row of cell tabs.
   * @param dataRowIdx The index of the row in the data collection.
   * @param visualRowIdx The index of the row in the screen.
   * @param columns The amount of columns contained in each row.
   * @param boxWidth The width of the row's container.
   * @param startY The y position where the whole (visible) tab grid starts.
   * @param cellStride The stride of the cell (the size of the cell + its gap).
   * @param edgeDirection -1 if clicking tabs in this row should scroll upwards,
   *                      +1 if it should scroll downwards, 0 to not scroll.
   */
  private void addCellRow (
    int dataRowIdx,
    int visualRowIdx,
    int columns,
    int boxWidth,
    int startY,
    int cellStride,
    int edgeDirection
  ) {
    var data = data();

    for (int col = 0; col < columns; col++) {
      int idx = (dataRowIdx * columns) + col;
      if (idx >= data.size()) break;

      int left = boxWidth - ((col + 1) * cellStride) + _layout.gap;
      int top = startY + (visualRowIdx * cellStride);

      if (col % 2 == 1) top += getOddColumnTopOffset();

      int right = left + _layout.cellSize;
      int bottom = top + _layout.cellSize;

      addCellTab(idx, new Rect(left, top, right, bottom), edgeDirection);
    }
  }

  /**
   * Adds a new cell tab at the position given.
   * @param idx The index of the tab it represents.
   * @param bounds The bounds of the tab.
   * @param edgeDirection -1 if clicking this tab should scroll upwards, +1 if
   *                      it should scroll downwards, 0 to not scroll.
   */
  private void addCellTab (int idx, Rect bounds, int edgeDirection) {
    var tab = new CellTab(bounds, data().get(idx), () -> {
      handleSelectTab(idx);

      if (edgeDirection < 0) prevOffset();
      else if (edgeDirection > 0) nextOffset();
    });

    tab.setAtEdge(edgeDirection != 0);

    _tabs.add(tab);
    _tabIndices.add(idx);
  }

  @Override
  protected boolean onMouseScrolled (double x, double y, double delta) {
    if (delta > 0) prevOffset();
    else if (delta < 0) nextOffset();

    // Consume the event, stopping its propagation.
    return true;
  }

  @Override
  protected void highlightActiveTab () {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setSelected(_tabIndices.get(i) == activeTabIdx());
    }
  }

  /**
   * Given available width, returns the amount of columns that fit within that
   * width. The value returned will never be higher than the column count
   * defined by the config.
   */
  private int getColumnCount (int availableWidth) {
    return Math.min(
      1 + Math.floorDiv(
        availableWidth - _layout.cellSize, _layout.cellSize + _layout.gap
      ),
      Config.tabBarCellColumns()
    );
  }

  /**
   * Returns the extra offset added to the top, in pixels, to odd columns.
   */
  private int getOddColumnTopOffset () {
    return (_layout.cellSize + _layout.gap) / 2;
  }

  /**
   * Returns the maximum amount of rows that can be fit within this element's
   * bounds.
   */
  private int getMaxVisibleRows (int cols, int cellSize, int stride) {
    int height = bounds().height() - stride;
    int stagger = cols > 1 ? getOddColumnTopOffset() / 2 : 0;
    int requiredHeight = cellSize + stagger;

    return height < requiredHeight
      ? 0
      : 1 + ((height - requiredHeight) / stride);
  }

  /**
   * Returns the y position where the fully visible part of the list starts.
   */
  private int getStartY (int visibleRows, int cols, int cellSize, int stride) {
    int height = bounds().height();
    if (height <= 0 || visibleRows <= 0) return 0;

    int availableHeight = height - stride;
    int topOffset = stride / 2;

    int stagger = cols > 1 ? getOddColumnTopOffset() : 0;
    int contentHeight = ((visibleRows - 1) * stride) + cellSize + stagger;

    return topOffset + (availableHeight - contentHeight) / 2;
  }

  private void prevOffset() {
    if (_rowOffset <= 0) return;

    _rowOffset -= 1;
    rebuild();
  }

  private void nextOffset() {
    if (_visibleRows <= 0 || _rowOffset >= _totalRows - _visibleRows) return;

    _rowOffset += 1;
    rebuild();
  }

  /**
   * @param cellSize The size of one cell in the cell layout.
   * @param gap The gap between two cells in the cell layout.
   */
  public record Layout (
    int cellSize,
    int gap
  ) {
    private static final int CELL_SIZE = 26;
    private static final int GAP = 2;

    public static final Layout DEFAULT = new Layout(
      CELL_SIZE,
      GAP
    );
  }
}
