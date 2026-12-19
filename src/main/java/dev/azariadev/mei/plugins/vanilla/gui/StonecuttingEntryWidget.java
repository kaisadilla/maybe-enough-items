package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.gui.components.ItemMeiSlot;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.StonecuttingEntry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class StonecuttingEntryWidget extends Box implements EntryWidget {
  private static final int INPUT_TOPLEFT_X = 6;
  private static final int INPUT_TOPLEFT_Y = 10;
  private static final int OUTPUT_TOPLEFT_X = 62 + 4;
  private static final int OUTPUT_TOPLEFT_Y = 6 + 4;

  private static final ResourceLocation TEX_BG =
    P.getId("mei", "textures/gui/info_stonecutting.png");

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  public StonecuttingEntryWidget (Rect bounds, StonecuttingEntry entry) {
    super(bounds);

    Renderable bg = (g, ctx) -> GuiDraw.drawTexture(
      g,
      TEX_BG,
      bounds().fromZero(),
      0, 0,
      bounds().width(), bounds().height(),
      128, 64
    );

    var inputSlot = entry.input().buildMeiSlot(
      new Vec2(INPUT_TOPLEFT_X, INPUT_TOPLEFT_Y)
    );

    var outputSlot = new ItemMeiSlot(
      new Vec2(OUTPUT_TOPLEFT_X, OUTPUT_TOPLEFT_Y),
      entry.output()
    );

    _renderables = List.of(bg, inputSlot, outputSlot);
    _listeners = List.of(inputSlot, outputSlot);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }
}
