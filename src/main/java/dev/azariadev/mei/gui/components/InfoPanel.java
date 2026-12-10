package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.info.InfoEntry;
import dev.azariadev.mei.port.P;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.types.Vec2;
import dev.azariadev.mei.util.GuiDraw;
import dev.azariadev.mei.vanilla.VanillaPlugin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InfoPanel
  extends AbstractContainerEventHandler
  implements Renderable, GuiEventListener, NarratableEntry
{
  // TODO: Move to resource pack.
  public static final int PANEL_LEFT_X = 0;
  public static final int PANEL_CENTER_X = 4;
  public static final int PANEL_RIGHT_X = 5;
  public static final int PANEL_END_X = 9;
  public static final int PANEL_TOP_Y = 0;
  public static final int PANEL_CENTER_Y = 4;
  public static final int PANEL_BOTTOM_Y = 5;
  public static final int PANEL_END_Y = 9;
  public static final int PANEL_TEX_WIDTH = 256;
  public static final int PANEL_TEX_HEIGHT = 256;

  public static final int TAB_OFFSET_X = 23;
  public static final int TAB_OFFSET_Y = 26;
  public static final int TAB_WIDTH = 26;
  public static final int TAB_HEIGHT = 31;
  public static final int ACTIVE_TAB_TOP_OFFSET = 2;
  public static final int ACTIVE_TAB_BOTTOM_OFFSET = 3;

  public static final int RENDERER_AREA_WITHOUT_PAGES = 231;
  public static final int RENDERER_AREA_WITH_PAGES = 206;

  public static final int CRAFTING_DEVICE_ROW_Y = 242;

  private static final ResourceLocation TEX_RECIPE_PANEL = P.getId(
    "mei", "textures/gui/recipe_panel.png"
  );

  private final List<InfoCategory> _tabs;
  private final Map<InfoCategory, List<InfoEntry>> _entries;

  private Rect _bounds = Rect.EMPTY;

  private final InfoPanelTabBar _tabBar;
  private final List<Renderable> _craftingWidgets = new ArrayList<>();

  private int _activeTabIdx = 0;

  public InfoPanel (List<InfoEntry> entries) {
    _entries = new HashMap<>();

    for (var entry : entries) {
      _entries
        .computeIfAbsent(entry.category(), c -> new ArrayList<>())
        .add(entry);
    }

    _tabs = Mei.provider().categories().stream()
      .filter(cat -> !_entries.getOrDefault(cat, List.of()).isEmpty())
      .toList();

    _tabBar = new InfoPanelTabBar();
    _tabBar.update(_tabs);
    _tabBar.setActiveTab(_activeTabIdx);
    _tabBar.setSelectTabHandler(this::handleSelectTab);

    updatePanels();

    var entr = _entries.get(VanillaPlugin.CRAFTING);
    if (entr == null) return;

    for (int i = 0; i < entr.size(); i++) {
      var pos = i % 3;

      _craftingWidgets.add(entr.get(i).buildWidget(new Vec2(24, 32 + (i * 70))));

      //_craftingWidgets.add(new CraftingRecipeRenderer(
      //  new Vec2(24, 32 + (i * 70)), entries.get(i)
      //));
    }
  }

  private void updatePanels () {

  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;

    var tabsRect = new Rect(
      bounds.left(),
      bounds.top() - TAB_HEIGHT + ACTIVE_TAB_BOTTOM_OFFSET,
      bounds.right(),
      bounds.top() + ACTIVE_TAB_BOTTOM_OFFSET
    );

    _tabBar.moveTo(tabsRect);
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (_bounds.isEmpty()) return;

    GuiDraw.drawTextureNineSliced(
      g,
      TEX_RECIPE_PANEL,
      _bounds,
      PANEL_LEFT_X, PANEL_CENTER_X, PANEL_RIGHT_X, PANEL_END_X,
      PANEL_TOP_Y, PANEL_CENTER_Y, PANEL_BOTTOM_Y, PANEL_END_Y,
      PANEL_TEX_WIDTH, PANEL_TEX_HEIGHT
    );

    _tabBar.render(g, mouseX, mouseY, partialTick);

    // TODO: This is all wrong, I'm just testing.
    GuiDraw.withTranslation(g, _bounds.left(), _bounds.top(), () -> {
      for (var crafting : _craftingWidgets) {
        crafting.render(g, mouseX, mouseY, partialTick);
      }
    });
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of(_tabBar);
  }

  @Override
  public NarrationPriority narrationPriority () {
    return NarrationPriority.FOCUSED;
  }

  @Override
  public void updateNarration (NarrationElementOutput out) {

  }

  private void handleSelectTab (int idx) {
    _activeTabIdx = idx;
    _tabBar.setActiveTab(idx);

    System.out.println(_entries.get(_tabs.get(idx)));
  }
}
