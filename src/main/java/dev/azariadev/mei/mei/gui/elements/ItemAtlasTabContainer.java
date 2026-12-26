package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.atlas.AtlasTab;
import it.unimi.dsi.fastutil.ints.IntSet;

import java.util.List;
import java.util.function.IntConsumer;

public abstract class ItemAtlasTabContainer extends Box {
  private List<AtlasTab> _data = List.of();
  private int _activeTabIdx = 0;

  private final IntConsumer _onSelectTab;

  public ItemAtlasTabContainer (IntConsumer onSelectTab) {
    _onSelectTab = onSelectTab;
  }

  protected List<AtlasTab> data () {
    return _data;
  }

  protected int activeTabIdx () {
    return _activeTabIdx;
  }

  protected void handleSelectTab (int idx) {
    _onSelectTab.accept(idx);
  }

  public void updateInfo (List<AtlasTab> tabs) {
    _data = tabs;

    rebuild();
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    rebuild();
  }

  /**
   * Updates the tabs to show the one at the index given as the active one.
   */
  public void setActiveTab (int index) {
    if (index == _activeTabIdx) return;
    _activeTabIdx = index;

    highlightActiveTab();
  }

  /**
   * Reads the array of indices given. If a tab's index is present in the array,
   * that tab is marked as empty (i.e. it doesn't have any entry). This will
   * unmark tabs that are no longer empty.
   */
  public abstract void setEmptyTabs (IntSet emptyTabs);

  /**
   * Returns the minimum amount of width this component requires to render
   * its content meaningfully.
   */
  public abstract int getMinimumWidth();

  /**
   * Returns the amount of width the tab container needs to render its contents
   * the way it's supposed to.
   */
  public abstract int getTargetWidth();

  /**
   * Given a maximum width, returns the width this component will actually use.
   * This method will return, at least, the minimum width this component needs.
   */
  public abstract int getRequiredWidth (int availableWidth);

  /**
   * This method is called whenever the elements of this container should be
   * rebuilt.
   */
  protected abstract void rebuild ();

  /**
   * This method is called whenever we should update which tab is highlighted as
   * active.
   */
  protected abstract void highlightActiveTab ();
}
