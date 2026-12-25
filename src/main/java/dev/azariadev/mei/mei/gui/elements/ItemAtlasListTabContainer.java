package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.types.Rect;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ItemAtlasListTabContainer extends ItemAtlasTabContainer {
  private final Layout _layout = Layout.DEFAULT;

  private final List<ItemAtlasTab> _tabs = new ArrayList<>();

  private int _rowOffset = 0;
  private int _totalRows = 0;
  private int _visibleRows = 0;

  public ItemAtlasListTabContainer (IntConsumer onSelectTab) {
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
    return _layout.listMinimumWidth;
  }

  @Override
  public int getTargetWidth() {
    return _layout.listTargetWidth;
  }

  @Override
  public int getRequiredWidth (int availableWidth) {
    var min = getMinimumWidth();
    if (availableWidth < min) return min;

    var target = getTargetWidth();
    if (availableWidth >= target) return target;

    return availableWidth;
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
    _totalRows = data.size();
    _visibleRows = 0;

    if (data.isEmpty()) return;

    int tabFullHeight = _layout.listTabHeight + _layout.listTabGap;
    int availableHeight = bounds().height() - (int)(1.5 * _layout.listTabHeight);

    _visibleRows = availableHeight < _layout.listTabHeight
      ? 0
      : 1 + ((availableHeight - _layout.listTabHeight) / tabFullHeight);

    int startY = getStartY(
      _visibleRows, _layout.listTabHeight, _layout.listTabGap
    );

    if (_rowOffset > 0) {
      var top = startY - tabFullHeight;

      var idx = _rowOffset - 1;

      addListTab(idx, top, true, () -> {
        handleSelectTab(idx);
        prevOffset();
      });
    }

    for (int i = 0; i < _visibleRows; i++) {
      int idx = _rowOffset + i;
      if (idx >= data.size()) break;

      int top = startY + (i * tabFullHeight);

      addListTab(idx, top, false, () -> handleSelectTab(idx));
    }

    if (data.size() > _rowOffset + _visibleRows) {
      var top = startY + (_visibleRows * tabFullHeight);

      var idx = _rowOffset + _visibleRows;

      addListTab(idx, top, true, () -> {
        handleSelectTab(idx);
        nextOffset();
      });
    }

    highlightActiveTab();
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
    int offsettedActiveIdx = activeTabIdx() - _rowOffset
      + (_rowOffset > 0 ? 1 : 0);

    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setSelected(i == offsettedActiveIdx);
    }
  }

  /**
   * Returns the x position where the fully visible part of the list starts.
   */
  private int getStartY (int visibleRows, int rowHeight, int rowGap) {
    var height = bounds().height();
    if (height <= 0 || visibleRows <= 0) return 0;

    var contentHeight = (visibleRows * rowHeight) + (visibleRows - 1) * rowGap;

    return (bounds().height() - contentHeight) / 2;
  }

  /**
   * Adds a list tab to the _tabs array.
   * @param idx The index of the tab it represents.
   * @param top The top of its bounds on the screen.
   * @param isAtEdge True if this tab is at an edge and should be marked as so.
   * @param callback What happens when the tab is clicked.
   */
  private void addListTab (
    int idx, int top, boolean isAtEdge, Runnable callback
  ) {
    var tabEl = new ListTab(
      new Rect(0, top, bounds().width(), top + _layout.listTabHeight),
      data().get(idx),
      callback
    );

    if (isAtEdge) tabEl.setAtEdge(true);

    _tabs.add(tabEl);
  }

  private void prevOffset () {
    if (_rowOffset <= 0) return;

    _rowOffset -= 1;
    rebuild();
  }

  private void nextOffset () {
    if (_rowOffset >= _totalRows - _visibleRows) return;

    _rowOffset += 1;
    rebuild();
  }

  /**
   * @param listTargetWidth The width the list layout is designed for.
   * @param listMinimumWidth The minimum width the list layout accepts.
   * @param listTabHeight A list tab's height.
   * @param listTabGap The gap between list tabs.
   */
  public record Layout (
    int listTargetWidth,
    int listMinimumWidth,
    int listTabHeight,
    int listTabGap
  ) {
    private static final int LIST_TARGET_WIDTH =
      (26 * 4) + (2 * 3);
    private static final int LIST_MINIMUM_WIDTH = (26 * 2) + 2;
    private static final int LIST_TAB_HEIGHT = 16;
    private static final int LIST_TAB_GAP = 2;

    public static final Layout DEFAULT = new Layout(
      LIST_TARGET_WIDTH,
      LIST_MINIMUM_WIDTH,
      LIST_TAB_HEIGHT,
      LIST_TAB_GAP
    );
  }
}
