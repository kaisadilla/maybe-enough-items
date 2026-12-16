package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.gui.components.Viewport;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import dev.azariadev.mei.util.Math2;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ItemAtlasTabContainer extends Viewport {
  private List<AtlasTab> _data = List.of();
  private int _activeTabIdx = 0;

  private List<ItemAtlasTab> _tabs = new ArrayList<>();
  private IntConsumer _onSelectTab;

  /**
   * The total height of the contents of the container.
   */
  private int _totalHeight = 0;

  public ItemAtlasTabContainer (IntConsumer onSelectTab) {
    _onSelectTab = onSelectTab;
  }

  public void update (List<AtlasTab> tabs) {
    _data = tabs;

    rebuildTabElements();
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);
    rebuildTabElements();
  }

  public void setActiveTab (int index) {
    _activeTabIdx = index;

    highlightActiveTab();
  }

  /**
   * Reads the array of indices given. If a tab's index is present in the array,
   * that tab is marked as empty (i.e. it doesn't have any entry).
   */
  public void setEmptyTabs (IntSet emptyTabs) {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setEmpty(emptyTabs.contains(i));
    }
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
  public int contentWidth () {
    return 0;
  }

  @Override
  public int contentHeight () {
    return 0;
  }

  private void rebuildTabElements () {
    _tabs.clear();

    switch (Config.tabBarStyle()) {
      case LIST -> rebuildTabList();
      case CELLS -> rebuildTabCells();
    }

    highlightActiveTab();
  }

  private void rebuildTabList () {
    if (_data.isEmpty()) return;

    for (int i = 0; i < _data.size(); i++) {
      int left = 0;
      int top = (i * (ItemAtlas.TAB_LIST_TAB_HEIGHT + ItemAtlas.TAB_LIST_GAP));
      int right = ItemAtlas.TAB_LIST_WIDTH;
      int bottom = top + ItemAtlas.TAB_LIST_TAB_HEIGHT;

      var tab = _data.get(i);
      var idx = i;

      _tabs.add(new ListTab(
        new Rect(left, top, right, bottom),
        tab,
        () -> _onSelectTab.accept(idx)
      ));
    }
  }

  private void rebuildTabCells () {
    if (_data.isEmpty()) return;

    int cols = Config.tabBarCellColumns();

    // The size of a cell if we count the gap to its right and bottom.
    int fullSize = ItemAtlas.TAB_CELL_SIZE + ItemAtlas.TAB_CELL_GAP;

    int vpHeight = bounds().height();
    // The maximum amount of rows we can see in the viewport. To make things
    // simpler, we do the calculation using the slightly smaller height odd
    // columns have available.
    int maxRowsInView = (vpHeight - (fullSize / 2)) / fullSize;
    if (maxRowsInView == 0) return;

    // If we can fit all tabs in less columns than the one specified in the
    // config, we do so because it looks nicer.
    cols = Math.min(Math2.groups(maxRowsInView, _data.size()), cols);
    if (cols == 0) return;

    var rightBound = bounds().width();

    for (int i = 0; i < _data.size(); i++) {
      int col = i % cols;
      int row = i / cols;

      // we draw columns from right to left (the rightmost column is the first
      // one).
      int left = rightBound - ((col + 1) * fullSize) + ItemAtlas.TAB_CELL_GAP;
      int top = row * fullSize;
      // Odd columns are offset by half the size of a tab.
      if (col % 2 == 1) top += fullSize / 2;

      int right = left + ItemAtlas.TAB_CELL_SIZE;
      int bottom = top + ItemAtlas.TAB_CELL_SIZE;

      var tab = _data.get(i);
      var idx = i;

      _tabs.add(new CellTab(
        new Rect(left, top, right, bottom),
        tab,
        () -> _onSelectTab.accept(idx)
      ));
    }
  }

  private void highlightActiveTab () {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setSelected(i == _activeTabIdx);
    }
  }
}
