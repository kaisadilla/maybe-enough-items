package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.api.exceptions.UnreachableError;
import dev.azariadev.mei.port.GuiDraw;
import dev.azariadev.mei.types.Rect;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public class ItemSlot extends AbstractWidget {
  private Rect _box;
  private GridEntry _entry;
  private Runnable _onClick;

  public ItemSlot (Rect box, GridEntry entry, Runnable onClick) {
    super(
      box.left(), box.top(), box.width(), box.height(),
      Component.translatable("TODO ")
    );

    _box = box;
    _entry = entry;
    _onClick = onClick;
  }

  public Rect getBox () {
    return _box;
  }

  public GridEntry getEntry () {
    return _entry;
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (_entry instanceof GridEntry.Item itemEntry) {
      var stack = itemEntry.item().getStack();

      GuiDraw.renderItem(g, stack, _box.left() + 1, _box.top() + 1);
    }
    else if (_entry instanceof GridEntry.GroupItem groupItemEntry) {
      var stack = groupItemEntry.item().getStack();

      GuiDraw.renderItem(
        g, stack, _box.left() + 1, _box.top() + 1
      );
    }
    else if (_entry instanceof GridEntry.CollapsedGroup group) {
      var items = group.group().items();
      if (items.size() > 1) {
        GuiDraw.renderItem(
          g, items.get(1).getStack(), _box.left() + 2, _box.top()
        );
      }
      if (!items.isEmpty()) {
        GuiDraw.withZ(g, 200, () -> GuiDraw.renderItem(
          g, items.get(0).getStack(), _box.left(), _box.top() + 2
        ));
      }
    }
    else throw new UnreachableError(GridEntry.class);

    if (isHovered) GuiDraw.fill(g, _box, ItemAtlas.ITEM_GRID_HOVER_BG_COL, 400);
  }

  public void renderTooltip (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (!isHovered) return;

    if (_entry instanceof GridEntry.Item it) {
      g.renderTooltip(
        Minecraft.getInstance().font, it.item().getStack(), (int)Minecraft.getInstance().mouseHandler.xpos(), (int)Minecraft.getInstance().mouseHandler.ypos()
      );
    }
    else if (_entry instanceof GridEntry.GroupItem groupIt) {
      renderExpandedGroupItemTooltip(g, groupIt, mouseX, mouseY);
    }
    else if (_entry instanceof GridEntry.CollapsedGroup group) {
      renderCollapsedGroupTooltip(g, group, mouseX, mouseY);
    }
    else throw new UnreachableError(GridEntry.class);
  }

  @Override
  public void onClick (double x, double y) {
    _onClick.run();
  }

  @Override
  public void playDownSound (SoundManager mgr) {}

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }

  private static void renderExpandedGroupItemTooltip (
    GuiGraphics g, GridEntry.GroupItem groupItem, int mouseX, int mouseY
  ) {
    var stack = groupItem.item().getStack();
    var tooltip = new ArrayList<>(Screen.getTooltipFromItem(
      Minecraft.getInstance(), stack
    ));

    tooltip.add(
      Component.translatable("mei.item_atlas.groups.collapse_tooltip")
        .withStyle(ChatFormatting.ITALIC)
        .withStyle(ChatFormatting.GRAY)
    );

    GuiDraw.withZ(g, 1000, () -> g.renderTooltip(
      Minecraft.getInstance().font,
      tooltip,
      stack.getTooltipImage(),
      stack,
      mouseX,
      mouseY
    ));
  }

  private static void renderCollapsedGroupTooltip (
    GuiGraphics g, GridEntry.CollapsedGroup group, int mouseX, int mouseY
  ) {
    List<Component> tooltip = List.of(
      Component.translatable("mei.item_atlas.group.TODO"),
      Component.translatable(
        "mei.item_atlas.groups.expand_tooltip",
        group.group().items().size()
      )
        .withStyle(ChatFormatting.ITALIC)
        .withStyle(ChatFormatting.GRAY)
    );

    GuiDraw.withZ(g, 1000, () -> GuiDraw.renderTooltip(
      g, tooltip, mouseX, mouseY
    ));
  }
}
