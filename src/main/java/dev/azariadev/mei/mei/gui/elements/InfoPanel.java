package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InfoPanel
  extends AbstractContainerEventHandler
  implements Renderable, NarratableEntry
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

  public static final int WIDGET_CONTAINER_OFFSET_HORIZONTAL = 6;
  public static final int WIDGET_CONTAINER_OFFSET_TOP = 6;
  public static final int WIDGET_CONTAINER_OFFSET_BOTTOM = 30;
  public static final int WORKSTATION_ROW_Y = 242;

  private static final ResourceLocation TEX_RECIPE_PANEL = P.getId(
    "mei", "textures/gui/background.png"
  );

  private Rect _bounds = Rect.EMPTY;

  private final InfoPanelTabBar _tabBar;
  private final List<InfoPanelWidgetContainer> _containers;
  private final List<InfoPanelWorkstationRow> _workstations;

  private int _activeTabIdx = 0;

  public InfoPanel (List<InfoEntry> entries) {
    Map<InfoCategory, List<InfoEntry>> byCategory = new HashMap<>();

    for (var entry : entries) {
      byCategory
        .computeIfAbsent(entry.category(), c -> new ArrayList<>())
        .add(entry);
    }

    var categories = Mei.registry().categories().stream()
      .filter(cat -> !byCategory.getOrDefault(cat, List.of()).isEmpty())
      .toList();

    _tabBar = new InfoPanelTabBar();
    _tabBar.update(categories);
    _tabBar.setActiveTab(_activeTabIdx);
    _tabBar.setSelectTabHandler(this::handleSelectTab);

    List<InfoPanelWidgetContainer> containers = new ArrayList<>();
    List<InfoPanelWorkstationRow> workstations = new ArrayList<>();

    for (var cat : categories) {
      var catEntries = byCategory.get(cat);
      if (catEntries == null) continue;

      containers.add(new InfoPanelWidgetContainer(cat, catEntries));

      var workstationBlocks = Mei.registry().getWorkstations(cat);
      workstations.add(new InfoPanelWorkstationRow(workstationBlocks));
    }

    _containers = List.copyOf(containers);
    _workstations = List.copyOf(workstations);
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

    var containerRect = new Rect(
      bounds.left() + WIDGET_CONTAINER_OFFSET_HORIZONTAL,
      bounds.top() + WIDGET_CONTAINER_OFFSET_TOP,
      bounds.right() - WIDGET_CONTAINER_OFFSET_HORIZONTAL,
      bounds.bottom() - WIDGET_CONTAINER_OFFSET_BOTTOM
    );

    var workstationsRect = new Rect(
      bounds.left() + 3,
      bounds.bottom() - 26,
      bounds.right() - 3,
      bounds.bottom() - 3
    );

    for (var cont : _containers) {
      cont.moveTo(containerRect);
    }

    for (var ws : _workstations) {
      ws.moveTo(workstationsRect);
    }

    if (!_containers.isEmpty()) {
      _containers.get(_activeTabIdx).rebuildWidgets();
    }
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

    if (!_containers.isEmpty()) {
      _containers.get(_activeTabIdx).render(g, mouseX, mouseY, partialTick);
    }

    if (!_workstations.isEmpty()) {
      _workstations.get(_activeTabIdx).render(g, mouseX, mouseY, partialTick);
    }
  }

  @Override
  public boolean isMouseOver (double x, double y) {
    return _bounds.contains(x, y);
  }

  @Override
  public @NonNull List<? extends GuiEventListener> children () {
    if (_containers.isEmpty()) {
      return List.of(_tabBar);
    }

    return List.of(
      _tabBar, _containers.get(_activeTabIdx), _workstations.get(_activeTabIdx)
    );
  }

  @Override
  public @NonNull NarrationPriority narrationPriority () {
    return NarrationPriority.FOCUSED;
  }

  @Override
  public void updateNarration (NarrationElementOutput out) {

  }

  private void handleSelectTab (int idx) {
    if (idx == _activeTabIdx) return;

    idx = Math.min(idx, _containers.size() - 1);

    _activeTabIdx = idx;
    _tabBar.setActiveTab(idx);

    if (!_containers.isEmpty()) {
      _containers.get(_activeTabIdx).rebuildWidgets();
    }
  }
}
