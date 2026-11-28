package dev.azariadev.mei.screen;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Config;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.atlas.AtlasCatalog;
import dev.azariadev.mei.atlas.AtlasEntry;
import dev.azariadev.mei.atlas.AtlasItem;
import dev.azariadev.mei.exceptions.UnreachableError;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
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

  // TODO: These settings will be driven by resource packs.
  private static final int SLOT_SIZE = 18;
  private static final int ITEM_CONTAINER_PADDING = 4;
  private static final int PANEL_GAP = 8;
  private static final int OUTER_MARGIN = 8;
  private static final int TAB_HEIGHT = 26;
  private static final int TAB_WIDTH = 26;
  private static final int TAB_GAP = 2;

  /**
   * The index of the tab that is currently active. Note that, since tabs may
   * be changed at any arbitrary point, this index may become invalid.
   */
  private static int _activeTabIdx = 0;

  private static List<ScreenTab> _tabs = new ArrayList<>();
  private static List<ScreenSlot> _slots = new ArrayList<>();

  // This triggers when a screen is open, or when the window is resized while
  // a screen is open.
  @SubscribeEvent
  public static void onScreenInit (ScreenEvent.Init.Post evt) {
    var screen = evt.getScreen();

    // If this event wasn't triggered by the active screen, ignore it.
    if (Minecraft.getInstance().screen != screen) return;

    rebuild();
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

    int itemContainerWidth
      = (columns * SLOT_SIZE) + (ITEM_CONTAINER_PADDING * 2);
    int itemContainerHeight = rightSpace.bottom();

    int itemContainerX = rightSpace.right() - itemContainerWidth;
    int itemContainerY = 0; // TODO: Arbitrary value.

    int tabX = itemContainerX - TAB_WIDTH;

    for (int i = 0; i < tabs.size(); i++) {
      int tabY = 16 + (i * (TAB_HEIGHT + TAB_GAP)); // TODO: 16 is an arbitrary value.
      if (tabY >= rightSpace.bottom()) break;

      var tab = tabs.get(i);

      _tabs.add(new ScreenTab(
        i, tabX, tabY, tabX + TAB_WIDTH, tabY + TAB_HEIGHT, tab.getIcon()
      ));
    }

    var entries = tabs.get(_activeTabIdx).getEntries();
    int itemContainerInnerHeight
      = rightSpace.bottom() - (ITEM_CONTAINER_PADDING * 2);

    int rows = itemContainerInnerHeight / SLOT_SIZE;

    for (int i = 0; i < entries.size(); i++) {
      int col = i % columns;
      int row = i / columns;
      if (row >= rows) break;

      var entry = entries.get(i);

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

      int itemX = itemContainerX + ITEM_CONTAINER_PADDING + (col * SLOT_SIZE);
      int itemY = itemContainerY + ITEM_CONTAINER_PADDING + (row * SLOT_SIZE);

      _slots.add(new ScreenSlot(
        itemX, itemY, itemX + SLOT_SIZE, itemY + SLOT_SIZE, it)
      );
    }
  }

  @SubscribeEvent
  public static void onScreenRender (ScreenEvent.Render.Post evt) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;

    var graphics = evt.getGuiGraphics();

    int mouseX = evt.getMouseX();
    int mouseY = evt.getMouseY();

    for (var tab : _tabs) {
      var hovered = isInside(
        tab.minX, tab.minY, tab.maxX, tab.maxY, mouseX, mouseY
      );

      int bgCol = tab.index == _activeTabIdx ? 0x40ffffff
        : hovered ? 0x20ffffff
        : 0x10ffffff;

      graphics.fill(tab.minX, tab.minY, tab.maxX, tab.maxY, bgCol);
      graphics.renderItem(tab.icon, tab.minX + 5, tab.minY + 5);
      graphics.renderItemDecorations(
        Minecraft.getInstance().font, tab.icon, tab.minX + 5, tab.minY + 5
      );
    }

    @Nullable ItemStack hoveredStack = null;
    for (var slot : _slots) {
      var hovered = isInside(
        slot.minX, slot.minY, slot.maxX, slot.maxY, mouseX, mouseY
      );

      var stack = slot.item().getStack();

      if (hovered) {
        graphics.fill(slot.minX, slot.minY, slot.maxX, slot.maxY, 0x40ffffff);
        hoveredStack = stack;
      }

      graphics.renderItem(stack, slot.minX + 1, slot.minY + 1);
      graphics.renderItemDecorations(
        Minecraft.getInstance().font, stack, slot.minX, slot.minY
      );
    }

    if (hoveredStack != null) {
      graphics.renderTooltip(
        Minecraft.getInstance().font, hoveredStack, mouseX, mouseY
      );
    }
  }

  @SubscribeEvent
  public static void onMouseButtonPressed (
    ScreenEvent.MouseButtonPressed.Pre evt
  ) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?>)) return;

    if (evt.getButton() != 0) return;

    int mouseX = (int)evt.getMouseX();
    int mouseY = (int)evt.getMouseY();

    for (var tab : _tabs) {
      if(!isInside(
        tab.minX, tab.minY, tab.maxX, tab.maxY, mouseX, mouseY
      )) continue;

      _activeTabIdx = tab.index;
      rebuild();
      evt.setCanceled(true);
      return;
    }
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
