package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.components.events.GuiEventListener;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class InfoPanelTabBar extends Box {
  public static final int ARROW_SIZE = 16;
  public static final int ARROW_PADDING = 5;
  public static final int ARROW_OUTER_SIZE = 21;

  private List<InfoCategory> _categories = List.of();
  private int _activeTabIdx = -1;

  private final List<InfoPanelTab> _tabs = new ArrayList<>();
  private @Nullable IntConsumer _onSelectTab = null;

  public void setSelectTabHandler (@Nullable IntConsumer handler) {
    _onSelectTab = handler;
  }

  public void update (List<InfoCategory> categories) {
    _categories = categories;
    rebuildTabs();
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    rebuildTabs();
  }

  public void setActiveTab (int idx) {
    _activeTabIdx = idx;

    highlightActiveTab();
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _tabs;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _tabs;
  }

  private void rebuildTabs () {
    if (bounds() == Rect.EMPTY) return;

    _tabs.clear();

    int availableWidth = bounds().width() - (21 * 2);
    int maxTabs = availableWidth / InfoPanel.TAB_WIDTH;
    int tabsWidth = maxTabs * InfoPanel.TAB_WIDTH;
    int leftPadding = (availableWidth - tabsWidth) / 2;

    for (int i = 0; i < _categories.size(); i++) {
      var left = ARROW_OUTER_SIZE + leftPadding + (i * InfoPanel.TAB_WIDTH);

      var rect = new Rect(
        left,
        0,
        left + InfoPanel.TAB_WIDTH,
        InfoPanel.TAB_HEIGHT
      );

      final int idx = i;
      var tab = new InfoPanelTab(rect, _categories.get(i));
      tab.setClickHandler(() -> handleClickTab(idx));

      _tabs.add(tab);
    }

    highlightActiveTab();
  }

  private void highlightActiveTab () {
    for (int i = 0; i < _tabs.size(); i++) {
      _tabs.get(i).setActive(i == _activeTabIdx);
    }
  }

  private void handleClickTab (int idx) {
    if (_onSelectTab != null) _onSelectTab.accept(idx);
  }
}
