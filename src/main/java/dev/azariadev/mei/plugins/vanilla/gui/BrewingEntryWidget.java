package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.BrewingEntry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class BrewingEntryWidget extends Box implements EntryWidget {
  private static final int ARROW_DURATION_IN_TICKS = 400;

  private static final Vec2 FUEL_TOPLEFT = new Vec2(6, 6);
  private static final Vec2 INGREDIENT_TOPLEFT = new Vec2(68, 6);
  private static final Vec2 INPUT_TOPLEFT = new Vec2(68, 40);
  private static final Vec2 OUTPUT_TOPLEFT = new Vec2(105, 40);

  private static final ResourceLocation TEX_BG =
    P.getId("mei", "textures/gui/info_brewing.png");

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  public BrewingEntryWidget (Rect bounds, BrewingEntry entry) {
    super(bounds);

    Renderable bg = (g, ctx) -> GuiDraw.drawTexture(
      g,
      TEX_BG,
      bounds().fromZero(),
      0, 0,
      bounds().width(), bounds().height(),
      128, 128
    );

    var fuelSlot = entry.fuel().buildMeiSlot(FUEL_TOPLEFT);
    var ingredientSlot = entry.ingredient().buildMeiSlot(INGREDIENT_TOPLEFT);
    var inputSlot = entry.input().buildMeiSlot(INPUT_TOPLEFT);
    var outputSlot = entry.output().buildMeiSlot(OUTPUT_TOPLEFT);

    _renderables = List.of(bg, fuelSlot, ingredientSlot, inputSlot, outputSlot);
    _listeners = List.of(fuelSlot, ingredientSlot, inputSlot, outputSlot);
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
