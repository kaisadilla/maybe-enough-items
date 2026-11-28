package dev.azariadev.mei.client;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.Config;
import dev.azariadev.mei.Main;
import dev.azariadev.mei.atlas.AtlasCatalog;
import dev.azariadev.mei.atlas.AtlasEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.FORGE,
  value = Dist.CLIENT)
public final class ItemBrowserOverlay {
  private static final Logger LOGGER = LogUtils.getLogger();

  private static final int COLUMNS = 12;
  private static final int SLOT_SIZE = 18;
  private static final int PADDING = 4;
  private static final int PANEL_GAP = 8;
  private static final int OUTER_MARGIN = 8;
  private static final int PANEL_WIDTH = (COLUMNS * SLOT_SIZE) + (PADDING * 2);

  private ItemBrowserOverlay () {
  }

  @SubscribeEvent
  public static void onScreenRender (ScreenEvent.Render.Post evt) {
    if (!(evt.getScreen() instanceof AbstractContainerScreen<?> screen)) {
      return;
    }

    var addRestTab = Config.addRestTab();

    var graphics = evt.getGuiGraphics();

    int mouseX = evt.getMouseX();
    int mouseY = evt.getMouseY();

    int panelX = screen.width - PANEL_WIDTH - OUTER_MARGIN;
    int panelY = OUTER_MARGIN;

    int panelHeight = screen.height - OUTER_MARGIN * 2;
    int rows = (panelHeight - PADDING * 2) / SLOT_SIZE;
    if (rows <= 0) return;

    int maxItems = COLUMNS * rows;

    var items = AtlasCatalog.getTabs(addRestTab).get(0);
    int visible = Math.min(items.getEntries().size(), maxItems);

    graphics.fill(
      panelX, panelY, panelX + PANEL_WIDTH, panelY + panelHeight, 0xD0101010
    );

    graphics.fill(panelX, panelY, panelX + PANEL_WIDTH, panelY + 1, 0xff555555);
    graphics.fill(
      panelX,
      panelY + panelHeight - 1,
      panelX + PANEL_WIDTH,
      panelY + panelHeight,
      0xFF555555
    );
    graphics.fill(panelX, panelY, panelX + 1, panelY + panelHeight, 0xFF555555);
    graphics.fill(
      panelX + PANEL_WIDTH - 1,
      panelY,
      panelX + PANEL_WIDTH,
      panelY + panelHeight,
      0xFF555555
    );

    ItemStack hoveredStack = null;

    for (int i = 0; i < visible; i++) {
      ItemStack stack;
      var entry = items.getEntries().get(i);

      if (entry instanceof AtlasEntry.Item it) {
        stack = it.item().getStack();
      }
      else if (entry instanceof AtlasEntry.Group group) {
        if (group.group().getItems().size() <= 0) continue;
        stack = group.group().getItems().get(0).getStack();
      }
      else {
        throw new AssertionError("Unreachable.");
      }

      int col = i % COLUMNS;
      int row = i / COLUMNS;

      int itemX = panelX + PADDING + col * SLOT_SIZE;
      int itemY = panelY + PADDING + row * SLOT_SIZE;

      var hovered =
        mouseX >= itemX
          && mouseX < itemX + SLOT_SIZE
          && mouseY >= itemY
          && mouseY < itemY + SLOT_SIZE;

      if (hovered) {
        graphics.fill(itemX, itemY, itemX + 16, itemY + 16, 0x80ffffff);

        hoveredStack = stack;
      }

      graphics.renderItem(stack, itemX, itemY);
      graphics.renderItemDecorations(
        Minecraft.getInstance().font, stack, itemX, itemY);
    }

    if (hoveredStack != null) {
      graphics.renderTooltip(
        Minecraft.getInstance().font, hoveredStack, mouseX, mouseY);
    }
  }
}
