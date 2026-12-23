package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.gui.textures.Texture;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.GrindingEntry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class GrindingEntryWidget extends Box implements EntryWidget {
  private static final double ROTATION_DURATION = 1;

  private static final Texture TEX_BG = new Texture(
    P.getId("mei", "textures/gui/info_grinding.png"), 0, 0, 128, 68, 128, 128
  );

  private static final Vec2 INPUT_1 = new Vec2(24, 9);
  private static final Vec2 INPUT_2 = new Vec2(24, 30);
  private static final Vec2 OUTPUT = new Vec2(104, 24);

  private final GrindingEntry _entry;

  private final Renderable _bg;

  private final List<Renderable> _renderables = new ArrayList<>();
  private final List<GuiEventListener> _listeners = new ArrayList<>();
  private final List<Updater> _updaters;

  public GrindingEntryWidget (Rect bounds, GrindingEntry entry) {
    super(bounds);

    _entry = entry;

    _bg = (g, ctx) -> GuiDraw.drawTexture(g, TEX_BG, bounds.fromZero());

    _updaters = List.of(new PeriodicCallback(ROTATION_DURATION, this::rebuild));
    
    rebuild();
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }

  @Override
  public List<? extends Updater> updaters () {
    return _updaters;
  }

  private void rebuild () {
    _renderables.clear();
    _listeners.clear();

    ItemStack input1;
    ItemStack input2;
    ItemStack output;
    
    switch (_entry.kind()) {
      case REPAIRING -> {
        input1 = P.getRandomlyDamagedItem(_entry.item().getItem());
        input2 = P.getRandomlyDamagedItem(_entry.item().getItem());

        output = P.combineItemsInGrindstone(input1, input2);
      }
      case DISENCHANTING -> {
        input1 = P.getRandomlyEnchantedItem(_entry.item().getItem(), 3);
        input2 = ItemStack.EMPTY;

        output = _entry.item();
      }
      default ->
        throw new IllegalStateException("Unexpected value: " + _entry.kind());
    }

    var i1 = new ItemMeiSlot(INPUT_1, input1);
    var i2 = new ItemMeiSlot(INPUT_2, input2);
    var out = new ItemMeiSlot(OUTPUT, output);

    _renderables.add(_bg);
    _renderables.add(i1);
    _renderables.add(i2);
    _renderables.add(out);

    _listeners.add(i1);
    _listeners.add(i2);
    _listeners.add(out);
  }
}
