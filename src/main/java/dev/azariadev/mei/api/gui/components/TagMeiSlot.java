package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.tooltip.ItemGridTooltip;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TagMeiSlot extends MeiSlot {
  private static final int TEX_TAG_X = 0;
  private static final int TEX_TAG_Y = 248;
  private static final int TEX_TAG_WIDTH = 8;
  private static final int TEX_TAG_HEIGHT = 8;
  private static final int TEX_SIZE = 256;

  private static final ResourceLocation TEX_WIDGETS =
    P.getId("mei", "textures/gui/widgets.png");

  private final TagKey<Item> _tag;
  private final ItemStack _stack;
  private final Component _modName;

  private int _x = 0; // The x offset of the item.
  private int _y = 0; // The w offset of the item.

  public TagMeiSlot (Rect bounds, TagKey<Item> tag) {
    super(bounds, P.getItemTagDisplayName(tag));

    _tag = tag;
    _modName = P.getModName(tag);

    var items = P.getItemsFromItemTag(tag);

    _stack = items.isEmpty() ? ItemStack.EMPTY : new ItemStack(items.get(0));

    recalculateItemOffsets();
  }

  public TagMeiSlot (Vec2 topLeft, TagKey<Item> tag) {
    this(topLeft.asTopLeft(ITEM_SIZE + 2, ITEM_SIZE + 2), tag);
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    recalculateItemOffsets();
  }

  @Override
  public MeiTooltip getDefaultTooltip () {
    var tooltip = new MeiTooltip();

    tooltip.add(P.withTagStyle(
      Component.literal("#")
        .append(P.getItemTagDisplayName(_tag))
    ));

    if (Minecraft.getInstance().options.advancedItemTooltips) {
      tooltip.add(P.withInternalNameStyle(
        Component.literal("#" + _tag.location().toString())
      ));
    }

    if (Config.displayModsInTooltips()) {
      tooltip.add(_modName);
    }

    tooltip.add(new ItemGridTooltip(_tag));

    return tooltip;
  }

  @Override
  protected void renderContent (GuiGraphics g, RenderContext ctx) {
    if (_stack.isEmpty()) return;

    GuiDraw.renderItem(g, _stack, _x, _y);
    GuiDraw.withZ(g, 200, () -> GuiDraw.drawTexture(
      g,
      TEX_WIDGETS,
      _x + ITEM_SIZE - TEX_TAG_WIDTH, _y + ITEM_SIZE - TEX_TAG_HEIGHT,
      TEX_TAG_WIDTH, TEX_TAG_HEIGHT,
      TEX_TAG_X, TEX_TAG_Y,
      TEX_TAG_WIDTH, TEX_TAG_HEIGHT,
      TEX_SIZE, TEX_SIZE
    ));
  }

  private void recalculateItemOffsets () {
    _x = bounds().left() + (bounds().width() - ITEM_SIZE) / 2;
    _y = bounds().top() + (bounds().height() - ITEM_SIZE) / 2;
  }
}
