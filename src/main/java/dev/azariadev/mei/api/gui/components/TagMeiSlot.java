package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.tooltip.ItemGridTooltip;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.info.ItemTagResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.mei.screen.screens.InfoScreen;
import dev.azariadev.mei.plugins.vanilla.info.TagsEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class TagMeiSlot extends MeiSlot {
  private static final int TEX_TAG_X = 0;
  private static final int TEX_TAG_Y = 248;
  private static final int TEX_TAG_WIDTH = 8;
  private static final int TEX_TAG_HEIGHT = 8;
  private static final int TEX_SIZE = 256;

  private static final ResourceLocation TEX_WIDGETS =
    P.getId("mei", "textures/gui/widgets.png");

  private static final double CYCLE_DURATION = 1;

  private final TagKey<Item> _tag;
  private final ItemStack _icon;
  private final Component _modName;

  private final List<ItemStack> _stacks;
  private int _displayIdx = 0;
  private @Nullable Component _itemModName = null;

  private int _x = 0; // The left offset of the item.
  private int _y = 0; // The w offset of the item.

  public TagMeiSlot (Rect bounds, TagKey<Item> tag) {
    super(bounds, P.getItemTagDisplayName(tag));

    _tag = tag;
    _modName = P.getModName(tag);

    var items = P.getItemsFromItemTag(tag);

    _icon = items.isEmpty() ? ItemStack.EMPTY : new ItemStack(items.get(0));
    _stacks = items.stream().map(it -> new ItemStack(it)).toList();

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

    var stack = getCurrentStack();
    if (!stack.isEmpty()) {
      var itemTooltip = P.getStackTooltip(stack);

      tooltip.add(P.withHotkeyInfoStyle(
        Component.translatable("mei.slot.list.tooltip.for_example")
      ));

      tooltip.add(itemTooltip);

      if (Config.displayModsInTooltips() && _modName != null) {
        tooltip.add(_modName);
      }
    }

    return tooltip;
  }

  @Override
  protected void renderContent (GuiGraphics g, RenderContext ctx) {
    if (_icon.isEmpty()) return;

    updateDisplayedIndex();

    GuiDraw.renderFakeItem(g, _icon, _x, _y);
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

  @Override
  protected void onClickCallback (int button, double x, double y) {
    List<InfoEntry> entries = List.of(new TagsEntry(new ItemTagResource(_tag)));

    var screen = Minecraft.getInstance().screen;

    if (screen instanceof InfoScreen infoScreen) {
      infoScreen.update(entries);
    }
    else if (screen != null) {
      Minecraft.getInstance().setScreen(new InfoScreen(screen, entries));
    }
  }

  private void updateDisplayedIndex () {
    if (_stacks.isEmpty()) {
      _displayIdx = -1;
      return;
    }

    _displayIdx = P.getStepProgressFromSeconds(CYCLE_DURATION, _stacks.size());
    _itemModName = P.getModName(_stacks.get(_displayIdx));
  }

  private ItemStack getCurrentStack () {
    return _displayIdx < 0 ? ItemStack.EMPTY : _stacks.get(_displayIdx);
  }

  private void recalculateItemOffsets () {
    _x = bounds().left() + (bounds().width() - ITEM_SIZE) / 2;
    _y = bounds().top() + (bounds().height() - ITEM_SIZE) / 2;
  }
}
