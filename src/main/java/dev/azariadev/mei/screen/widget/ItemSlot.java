package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.api.exceptions.UnreachableError;
import dev.azariadev.mei.gui.components.MeiSlot;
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
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

public class ItemSlot extends AbstractWidget {
  private Rect _bounds;
  private GridEntry _entry;
  private Runnable _onClick;

  public ItemSlot (Rect box, GridEntry entry, Runnable onClick) {
    super(
      box.left(), box.top(), box.width(), box.height(),
      Component.translatable("TODO ")
    );

    _bounds = box;
    _entry = entry;
    _onClick = onClick;
  }

  public Rect getBox () {
    return _bounds;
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

      GuiDraw.renderItem(g, stack, _bounds.left() + 1, _bounds.top() + 1);
    }
    else if (_entry instanceof GridEntry.GroupItem groupItemEntry) {
      var stack = groupItemEntry.item().getStack();

      GuiDraw.renderItem(
        g, stack, _bounds.left() + 1, _bounds.top() + 1
      );
    }
    else if (_entry instanceof GridEntry.CollapsedGroup group) {
      var items = group.group().items();
      if (items.size() > 1) {
        GuiDraw.renderItem(
          g, items.get(1).getStack(), _bounds.left() + 2, _bounds.top()
        );
      }
      if (!items.isEmpty()) {
        GuiDraw.withZ(g, 200, () -> GuiDraw.renderItem(
          g, items.get(0).getStack(), _bounds.left(), _bounds.top() + 2
        ));
      }
    }
    else throw new UnreachableError(GridEntry.class);

    if (isHovered) GuiDraw.fill(g, _bounds, ItemAtlas.ITEM_GRID_HOVER_BG_COL, 400);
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

  public MeiSlot buildMeiSlot (
    IntConsumer expandHandler, IntConsumer collapseHandler
  ) {
    MeiSlot slot;

    if (_entry instanceof GridEntry.Item itemEntry) {
      var stack = itemEntry.item().getStack();

      slot = new MeiSlot(_bounds, stack);
    }
    else if (_entry instanceof GridEntry.GroupItem groupItemEntry) {
      var stack = groupItemEntry.item().getStack();

      slot = new MeiSlot(_bounds, stack);

      slot.setClickHandler(btn -> {
        if (Screen.hasAltDown() && btn == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
          collapseHandler.accept(groupItemEntry.groupIndex());
          return true;
        }

        return false;
      });

      slot.setTooltipSupplier(() -> {
        var tooltip = slot.getDefaultItemTooltip();

        tooltip.add(Component.empty());
        tooltip.add(
          Component.translatable("mei.item_atlas.groups.collapse_tooltip")
            .withStyle(ChatFormatting.ITALIC)
            .withStyle(ChatFormatting.GRAY)
        );

        return tooltip;
      });
    }
    else if (_entry instanceof GridEntry.CollapsedGroup group) {
      var items = group.group().items();

      slot = new MeiSlot(_bounds, items.isEmpty() ? ItemStack.EMPTY : items.get(0).getStack()); // TODO group slot.

      slot.setClickHandler(btn -> {
        if (Screen.hasAltDown() && btn == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
          expandHandler.accept(group.groupIndex());
          return true;
        }

        return false;
      });

      slot.setTooltipSupplier(() -> List.of(
        Component.translatable("mei.item_atlas.group.TODO"),
        Component.translatable(
            "mei.item_atlas.groups.expand_tooltip",
            group.group().items().size()
          )
          .withStyle(ChatFormatting.ITALIC)
          .withStyle(ChatFormatting.GRAY)
      ));

      //var items = group.group().items();
      //if (items.size() > 1) {
      //  GuiDraw.renderItem(
      //    g, items.get(1).getStack(), _bounds.left() + 2, _bounds.top()
      //  );
      //}
      //if (!items.isEmpty()) {
      //  GuiDraw.withZ(g, 200, () -> GuiDraw.renderItem(
      //    g, items.get(0).getStack(), _bounds.left(), _bounds.top() + 2
      //  ));
      //}
    }
    else throw new UnreachableError(GridEntry.class);

    slot.setBackgroundPadding(0);
    return slot;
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
