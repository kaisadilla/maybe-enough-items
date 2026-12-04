package dev.azariadev.mei.screen.widget;

import dev.azariadev.mei.exceptions.UnreachableError;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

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
    if (isHovered) GuiDraw.fill(g, _box, 0x40ffffff);

    if (_entry instanceof GridEntry.Item itemEntry) {
      var stack = itemEntry.item().getStack();

      GuiDraw.renderItem(g, stack, _box.left() + 1, _box.top() + 1);

      if (isHovered) {
        GuiDraw.withZ(g, 1000, () -> g.renderTooltip(
          Minecraft.getInstance().font, stack, mouseX, mouseY
        ));
      }
    }
    else if (_entry instanceof GridEntry.GroupItem groupItemEntry) {
      GuiDraw.renderItem(
        g, groupItemEntry.item().getStack(), _box.left() + 1, _box.top() + 1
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
        GuiDraw.withZ(g, 300, () ->GuiDraw.renderItem(
          g, items.get(0).getStack(), _box.left(), _box.top() + 2
        ));
      }

      if (isHovered) {
        renderCollapsedGroupTooltip(g, group, mouseX, mouseY);
      }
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

  private static void renderCollapsedGroupTooltip (
    GuiGraphics g, GridEntry.CollapsedGroup groupItem, int mouseX, int mouseY
  ) {
    List<Component> tooltip = List.of(
      Component.translatable("mei.item_atlas.group.TODO"),
      Component.translatable(
        "mei.item_atlas.groups.expand_tooltip",
        groupItem.group().items().size()
      )
        .withStyle(ChatFormatting.ITALIC)
        .withStyle(ChatFormatting.GRAY)
    );

    GuiDraw.withZ(g, 1000, () -> GuiDraw.renderTooltip(
      g, tooltip, mouseX, mouseY
    ));
  }
}
