package dev.azariadev.mei.api.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.mei.atlas.AtlasGroup;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;

public class AtlasGroupMeiSlot extends MeiSlot {
  public static final int ITEM_SIZE = 16;

  private final AtlasGroup _group;

  private int _x = 0;
  private int _y = 0;

  public AtlasGroupMeiSlot (Rect bounds, AtlasGroup group) {
    super(bounds, group.displayName());

    _group = group;

    recalculateGroupOffsets();
  }

  public AtlasGroupMeiSlot (Vec2 topLeft, AtlasGroup group) {
    this(topLeft.asTopLeft(ITEM_SIZE + 2, ITEM_SIZE + 2), group);
  }

  @Override
  public void moveTo (Rect bounds) {
    super.moveTo(bounds);

    recalculateGroupOffsets();
  }

  @Override
  public MeiTooltip getDefaultTooltip () {
    var tooltip = new ArrayList<Component>();
    tooltip.add(_group.displayName());

    return MeiTooltip.simple(tooltip);
  }

  @Override
  protected void renderContent (GuiGraphics g, RenderContext ctx) {
    if (_group.items().size() > 1) {
      var it = _group.items().get(1);
      GuiDraw.renderFakeItem(g, it.getStack(), _x + 1, _y - 1);
    }

    if (!_group.items().isEmpty()) {
      var it = _group.items().get(0);

      GuiDraw.withZ(g, 200, () -> {
        GuiDraw.renderFakeItem(g, it.getStack(), _x - 1, _y + 1);
      });
    }
  }

  private void recalculateGroupOffsets () {
    _x = bounds().left() + (bounds().width() - ITEM_SIZE) / 2;
    _y = bounds().top() + (bounds().height() - ITEM_SIZE) / 2;
  }
}
