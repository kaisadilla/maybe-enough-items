package dev.azariadev.mei.screen;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Config;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.atlas.AtlasCatalog;
import dev.azariadev.mei.atlas.AtlasEntry;
import dev.azariadev.mei.atlas.AtlasItem;
import dev.azariadev.mei.exceptions.UnreachableError;
import dev.azariadev.mei.graphics.GuiDrawer;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.FORGE,
  value = Dist.CLIENT
)
public final class ItemAtlasOverlay {
  private ItemAtlasOverlay () {}

  private static final Logger LOGGER = LogUtils.getLogger();

  private static final ResourceLocation GRID_TEXTURE =
    ResourceLocation.fromNamespaceAndPath("mei", "textures/gui/grid.png");

  private static final ResourceLocation BUTTONS =
    ResourceLocation.fromNamespaceAndPath("mei", "textures/gui/buttons.png");

  // TODO: These settings will be driven by resource packs.
  private static final int SLOT_SIZE = 18;
  private static final int TAB_HEIGHT = 26;
  private static final int TAB_WIDTH = 26;
  private static final int TAB_GAP = 2;

  private static final int ITEM_PANEL_PADDING = 2;
  private static final int ITEM_PANEL_GAP = 2;

  private static final int NAVBAR_BUTTON_SIZE = 20;

  //region UI elements
  /**
   * The rect actually occupied by the item atlas.
   */
  private static Rect _atlasRect = Rect.EMPTY;
  /**
   * The rect of the inner area of the item container.
   */
  private static Rect _itemGridRect = Rect.EMPTY;

  private static List<ScreenTab> _tabs = new ArrayList<>();
  private static List<ScreenSlot> _slots = new ArrayList<>();

  private static PageNavbar _navbar = new PageNavbar();
  private static @Nullable Searchbox _searchbox = null;
  //endregion UI elements

  //region UI state
  /**
   * The index of the tab that is currently active. Note that, since tabs may
   * be changed at any arbitrary point, this index may become invalid.
   */
  private static int _activeTabIdx = 0;
  /**
   * The amount of pages in the current tab.
   */
  private static int _pages = 0;
  /**
   * The index of the page that is currently active.
   */
  private static int _activePageIdx = 0;
  //endregion UI state

  // This triggers when a screen is open, or when the window is resized while
  // a screen is open.
  @SubscribeEvent
  public static void onScreenInit (ScreenEvent.Init.Post evt) {
    var screen = evt.getScreen();

    // If this event wasn't triggered by the active screen, ignore it.
    if (Minecraft.getInstance().screen != screen) return;

    rebuild();

    if(_searchbox != null) _searchbox.attach(evt);
  }

  /**
   * Rebuilds the entire overlay.
   */
  private static void rebuild () {
    _tabs.clear();
    _slots.clear();

    var addRestTab = Config.addRestTab();
    var columns = Config.atlasColumns();

    var tabs = AtlasCatalog.getTabs(addRestTab);
    if (tabs.isEmpty()) return;
    // If tabs have changed, our index may be out of bounds.
    if (_activeTabIdx >= tabs.size()) _activeTabIdx = 0;

    var rightSpace = ScreenSpace.right();

    int itemPanelWidth
      = (columns * SLOT_SIZE) + (ITEM_PANEL_PADDING * 2);

    var itemPanelRect = new Rect(
      rightSpace.right() - itemPanelWidth,
      0,
      rightSpace.right(),
      rightSpace.bottom()
    );
    var itemPanelInnerRect = itemPanelRect.withPadding(ITEM_PANEL_PADDING);

    var navbarRect = new Rect(
      itemPanelInnerRect.left(),
      itemPanelInnerRect.top(),
      itemPanelInnerRect.right(),
      itemPanelInnerRect.top() + NAVBAR_BUTTON_SIZE
    );

    var searchboxRect = new Rect(
      itemPanelInnerRect.left(),
      itemPanelInnerRect.bottom() - 30,
      itemPanelInnerRect.right(),
      itemPanelInnerRect.bottom()
    );

    var itemGridRect = new Rect(
      itemPanelInnerRect.left(),
      navbarRect.bottom() + ITEM_PANEL_GAP,
      itemPanelInnerRect.right(),
      searchboxRect.top() + ITEM_PANEL_GAP
    );

    var tabsRect = new Rect(
      itemPanelRect.left() - TAB_WIDTH,
      16, // TODO: Arbitrary value
      itemPanelRect.left(),
      rightSpace.bottom()
    );

    var entries = tabs.get(_activeTabIdx).getEntries();
    int rows = (itemGridRect.bottom() - itemGridRect.top()) / SLOT_SIZE;
    int slotsPerPage = rows * columns;
    _pages = (entries.size() + slotsPerPage - 1) / slotsPerPage;

    if (_activePageIdx >= _pages) _activePageIdx = 0;

    // Build the tab bar.
    var tabX = tabsRect.left();
    for (int i = 0; i < tabs.size(); i++) {
      int tabY = 16 + (i * (TAB_HEIGHT + TAB_GAP)); // TODO: 16 is an arbitrary value.
      if (tabY >= rightSpace.bottom()) break;

      var tab = tabs.get(i);

      _tabs.add(new ScreenTab(
        i, tabX, tabY, tabX + TAB_WIDTH, tabY + TAB_HEIGHT, tab.getIcon()
      ));
    }

    // Build the navbar.
    _navbar.update(navbarRect, _pages, _activePageIdx);

    if (_searchbox == null) _searchbox = new Searchbox();
    _searchbox.update(searchboxRect);

    if (_pages > 0) {
      int gridX = itemGridRect.left();
      int gridY = itemGridRect.top();

      for (int i = 0; i < slotsPerPage; i++) {
        int itemIdx = i + (_activePageIdx * slotsPerPage);
        if (itemIdx >= entries.size()) break;

        int col = i % columns;
        int row = i / columns;
        if (row >= rows) break;

        var entry = entries.get(itemIdx);

        AtlasItem it;

        if (entry instanceof AtlasEntry.Item itemEntry) {
          it = itemEntry.item();
        }
        else if (entry instanceof AtlasEntry.Group groupEntry) {
          // TODO: Temporary.
          var items = groupEntry.group().getItems();
          if (items.size() <= 0) continue;
          it = items.get(0);
        }
        else throw new UnreachableError(AtlasEntry.class);

        int itemX = gridX + (col * SLOT_SIZE);
        int itemY = gridY + (row * SLOT_SIZE);

        _slots.add(new ScreenSlot(
          itemX, itemY, itemX + SLOT_SIZE, itemY + SLOT_SIZE, row, col, it)
        );
      }
    }

    _atlasRect = new Rect(
      tabX, rightSpace.top(), rightSpace.right(), rightSpace.bottom()
    );
    _itemGridRect = itemGridRect;
  }

  @SubscribeEvent
  public static void onScreenRender (ScreenEvent.Render.Post evt) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?> screen)) return;

    var g = new GuiDrawer(evt.getGuiGraphics());
    var mcFont = Minecraft.getInstance().font;

    int mouseX = evt.getMouseX();
    int mouseY = evt.getMouseY();

    // Draw the tab bar.
    for (var tab : _tabs) {
      var hovered = isInside(
        tab.minX, tab.minY, tab.maxX, tab.maxY, mouseX, mouseY
      );

      int bgCol = tab.index == _activeTabIdx ? 0x40ffffff
        : hovered ? 0x20ffffff
        : 0x10ffffff;

      g.fill(tab.minX, tab.minY, tab.maxX, tab.maxY, bgCol);
      g.renderItem(tab.icon, tab.minX + 5, tab.minY + 5);
      g.renderItemDecorations(
        mcFont, tab.icon, tab.minX + 5, tab.minY + 5
      );
    }

    // Draw the navbar.
    _navbar.draw(g, mouseX, mouseY);

    // Draw the item grid.
    int rowsHeight
      = ((_itemGridRect.bottom() - _itemGridRect.top()) / SLOT_SIZE) * SLOT_SIZE;

    drawTiledTexture(
      g,
      GRID_TEXTURE,
      _itemGridRect.left(),
      _itemGridRect.top(),
      _itemGridRect.right(),
      _itemGridRect.top() + rowsHeight,
      SLOT_SIZE * 2,
      SLOT_SIZE * 2,
      2,
      2
    );

    @Nullable ItemStack hoveredStack = null;
    for (var slot : _slots) {
      var hovered = isInside(
        slot.minX, slot.minY, slot.maxX, slot.maxY, mouseX, mouseY
      );

      var stack = slot.item().getStack();

      //var isBlack = ((slot.row % 2) + (slot.col % 2)) == 1;

      g.renderItem(stack, slot.minX + 1, slot.minY + 1);
      g.renderItemDecorations(mcFont, stack, slot.minX, slot.minY);

      if (hovered) {
        hoveredStack = stack;
        g.fill(slot.minX, slot.minY, slot.maxX, slot.maxY, 10, 0x40ffffff);
      }
    }

    if (hoveredStack != null) {
      g.renderTooltip(mcFont, hoveredStack, mouseX, mouseY);
    }
  }

  @SubscribeEvent
  public static void onMouseButtonPressed (
    ScreenEvent.MouseButtonPressed.Pre evt
  ) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;

    if (evt.getButton() != 0) return;

    int px = (int)evt.getMouseX();
    int py = (int)evt.getMouseY();

    if (_pages > 1) {
      _navbar.leftClick(px, py).ifPresent(btn -> {
        switch (btn) {
          case PREVIOUS -> previousPage();
          case NEXT -> nextPage();
        };
      });
    }

    for (var tab : _tabs) {
      if(!isInside(tab.minX, tab.minY, tab.maxX, tab.maxY, px, py)) continue;

      _activeTabIdx = tab.index;
      rebuild();
      evt.setCanceled(true);
      return;
    }
  }

  @SubscribeEvent
  public static void onMouseScrolled (ScreenEvent.MouseScrolled.Pre evt) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;

    int mouseX = (int)evt.getMouseX();
    int mouseY = (int)evt.getMouseY();

    if (_atlasRect.contains(mouseX, mouseY)) {
      var delta = evt.getScrollDelta();

      if (_pages > 1) {
        if (delta < -0.1f) previousPage();
        else if (delta > 0.1f) nextPage();
      }

      evt.setCanceled(true);
    }
  }

  private static void nextPage () {
    if (_pages < 2) return;

    _activePageIdx = (_activePageIdx + 1) % _pages;
    rebuild();
  }

  private static void previousPage () {
    if (_pages < 2) return;

    _activePageIdx = Math.floorMod(_activePageIdx - 1, _pages);
    rebuild();
  }

  private record ScreenTab (
    int index,
    int minX,
    int minY,
    int maxX,
    int maxY,
    ItemStack icon
  ) {}

  private record ScreenSlot (
    int minX,
    int minY,
    int maxX,
    int maxY,
    int row,
    int col,
    AtlasItem item
  ) {}

  /**
   * Returns true if the position given is inside the rectangle described.
   */
  private static boolean isInside (
    int minX, int minY, int maxX, int maxY, int px, int py
  ) {
    return px >= minX && px < maxX && py >= minY && py < maxY;
  }

  private static void drawTiledTexture (
    GuiDrawer g,
    ResourceLocation tex,
    int minX,
    int minY,
    int maxX,
    int maxY,
    int tileWidth,
    int tileHeight,
    int texWidth,
    int texHeight
  ) {
    if (maxX <= minX || maxY <= minY) return;

    g.enableBlend();
    g.enableScissor(minX, minY, maxX, maxY);

    try {
      for (int dy = 0; dy < maxY - minY; dy += tileHeight) {
        for (int dx = 0; dx < maxX - minX; dx += tileWidth) {
          g.blit(
            tex,
            minX + dx, minY + dy,
            tileWidth, tileHeight,
            0f, 0f,
            texWidth, texHeight,
            texWidth, texHeight
          );
        }
      }
    }
    finally {
      g.disableScissor();
    }
  }

  @SuppressWarnings("unused")
  private static void __DEBUG_drawSquares (GuiGraphics graphics) {
    var right = ScreenSpace.right();
    var left = ScreenSpace.left();
    var top = ScreenSpace.top();
    var bottom = ScreenSpace.bottom();

    graphics.fill(right.left(), right.top(), right.right(), right.bottom(), 0x80ff0000);
    graphics.fill(left.left(), left.top(), left.right(), left.bottom(), 0x8000ff00);
    graphics.fill(top.left(), top.top(), top.right(), top.bottom(), 0x800000ff);
    graphics.fill(bottom.left(), bottom.top(), bottom.right(), bottom.bottom(), 0x80ff00ff);
  }
}
