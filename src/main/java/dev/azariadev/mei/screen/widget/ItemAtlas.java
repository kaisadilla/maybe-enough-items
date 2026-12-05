package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.atlas.AtlasEntry;
import dev.azariadev.mei.atlas.AtlasTab;
import dev.azariadev.mei.exceptions.UnreachableError;
import dev.azariadev.mei.filter.Filter;
import dev.azariadev.mei.types.Rect;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class ItemAtlas
  extends AbstractContainerEventHandler
  implements Renderable
{
  // TODO: These settings will be driven by resource packs.
  public static final int SLOT_SIZE = 18;
  private static final int TAB_HEIGHT = 26;
  private static final int TAB_WIDTH = 26;
  private static final int TAB_GAP = 2;

  private static final int ITEM_PANEL_PADDING = 2;

  private Rect _box = Rect.EMPTY;

  private TabContainer _tabContainer = new TabContainer(this::handleSelectTab);
  private ItemPanel _itemPanel = new ItemPanel();

  /**
   * A list of the tabs currently managed by this item atlas.
   */
  private List<AtlasTab> _tabs = List.of();
  /**
   * The index of the tab that is currently active.
   */
  private int _activeTabIdx = 0;
  /**
   * Maps each atlas tab to a set of group indices. Members of that set indicate
   * which groups are currently expanded in that tab.
   */
  private HashMap<AtlasTab, IntSet> _expandedGroups = new HashMap<>();
  private Filter _filter = new Filter("");

  public ItemAtlas () {
    _itemPanel.setFilterChangeHandler(this::handleUpdateFilter);
    _itemPanel.setExpandGroupHandler(this::handleExpandGroup);
    _itemPanel.setCollapseGroupHandler(this::handleCollapseGroup);
  }

  /**
   * Updates the information held by this item atlas.
   */
  public void update (List<AtlasTab> tabs) {
    _tabs = tabs;

    _expandedGroups.clear();
    for (var tab : _tabs) _expandedGroups.put(tab, new IntOpenHashSet());

    if (_activeTabIdx >= _tabs.size()) _activeTabIdx = 0;

    _tabContainer.update(_tabs);
    _tabContainer.setActiveTab(_activeTabIdx);
    _itemPanel.update(getCurrentEntries());
  }

  /**
   * Moves this item atlas to the rect given.
   */
  public void moveTo (Rect space) {
    var columns = Config.atlasColumns();

    int itemPanelWidth = (columns * SLOT_SIZE) + (ITEM_PANEL_PADDING * 2);

    var itemPanelRect = new Rect(
      space.right() - itemPanelWidth,
      space.top(),
      space.right(),
      space.bottom()
    );
    var itemPanelInnerRect = itemPanelRect.withPadding(ITEM_PANEL_PADDING);

    var tabsRect = new Rect(
      itemPanelRect.left() - TAB_WIDTH,
      itemPanelRect.top() + 16, // TODO: Arbitrary value
      itemPanelRect.left(),
      space.bottom()
    );

    _tabContainer.moveTo(tabsRect);
    _itemPanel.moveTo(itemPanelInnerRect);

    _box = new Rect(
      tabsRect.left(),
      space.top(),
      space.right(),
      space.bottom()
    );
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    _tabContainer.render(g, mouseX, mouseY, partialTick);
    _itemPanel.render(g, mouseX, mouseY, partialTick);
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(_tabContainer, _itemPanel);
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _box.contains((int)x, (int)y);
  }

  @Override
  public boolean mouseScrolled (double x, double y, double delta) {
    if (!isMouseOver(x, y)) return false;

    if (super.mouseScrolled(x, y, delta)) return true;

    // Consume the event, stopping its propagation.
    return true;
  }

  @Override
  public boolean mouseClicked (double x, double y, int button) {
    var handled = super.mouseClicked(x, y, button);
    if (!handled) setFocused(null);

    return handled;
  }

  public boolean isSearchboxFocused () {
    return getFocused() == _itemPanel && _itemPanel.isTextboxFocused();
  }

  private void handleSelectTab (int idx) {
    _activeTabIdx = idx;
    _tabContainer.setActiveTab(idx);
    _itemPanel.update(getCurrentEntries());
  }

  private void handleUpdateFilter (Filter filter) {
    _filter = filter;
    _itemPanel.update(getCurrentEntries());
  }

  private void handleExpandGroup (int groupId) {
    getActiveExpandSet().add(groupId);
    _itemPanel.update(getCurrentEntries());
  }

  private void handleCollapseGroup (int groupId) {
    getActiveExpandSet().remove(groupId);
    _itemPanel.update(getCurrentEntries());
  }

  /**
   * Returns a list with the entries that are currently shown in the item panel.
   * This method expands groups that are expanded and filter entries according
   * to the current content.
   * @return
   */
  private List<GridEntry> getCurrentEntries () {
    List<GridEntry> entries = new ArrayList<>();

    var activeTab = _tabs.get(_activeTabIdx);
    var expandSet = getActiveExpandSet();

    for (var entry : activeTab.getEntries()) {
      if (entry instanceof AtlasEntry.Item it) {
        if (_filter.match(it.item())) {
          entries.add(new GridEntry.Item(it.item()));
        }
      }
      else if (entry instanceof AtlasEntry.Group g) {
        var expanded = expandSet.contains(g.index());

        if (expanded) {
          for (var it : g.group().items()) {
            if (_filter.match(it)) {
              entries.add(new GridEntry.GroupItem(it, g.group(), g.index()));
            }
          }
        }
        else {
          if (_filter.anyMatchIt(g.group().items())) {
            entries.add(new GridEntry.CollapsedGroup(g.group(), g.index()));
          }
        }
      }
      else throw new UnreachableError(AtlasEntry.class);
    }

    return entries;
  }

  private IntSet getActiveExpandSet () {
    var set = _expandedGroups.get(_tabs.get(_activeTabIdx));
    if (set == null) {
      set = new IntOpenHashSet();
      _expandedGroups.put(_tabs.get(_activeTabIdx), new IntOpenHashSet());
    }

    return set;
  }
}
