package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.CraftingEntry;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CraftingEntryWidget extends Box implements EntryWidget {
  private record InputSlot (
    int col,
    int row,
    ItemStack itemStack
  ) {}

  // TODO: Derive this from CraftingEntry?
  private static final int CRAFTING_GRID_TOPLEFT_X = 6;
  private static final int CRAFTING_GRID_TOPLEFT_Y = 6;
  private static final int CRAFTING_OUTPUT_TOPLEFT_X = 96 + 4;
  private static final int CRAFTING_OUTPUT_TOPLEFT_Y = 20 + 4;

  private static final ResourceLocation TEX_BG =
    P.getId("mei", "textures/gui/info_crafting.png");

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  public CraftingEntryWidget (Rect bounds, CraftingEntry entry) {
    super(bounds);

    Renderable bg = (g, ctx) -> GuiDraw.drawTexture(
      g,
      TEX_BG,
      bounds().fromZero(),
      0, 0,
      bounds().width(), bounds().height(),
      128, 128
    );
    var inputSlots = buildInputSlots(entry);
    var outputSlot = buildOutputSlot(entry);

    List<Renderable> children = new ArrayList<>(inputSlots.size() + 1);
    children.add(bg);
    children.addAll(inputSlots);
    children.add(outputSlot);

    List<GuiEventListener> listeners = new ArrayList<>(inputSlots.size() + 1);
    listeners.addAll(inputSlots);
    listeners.add(outputSlot);

    _renderables = List.copyOf(children);
    _listeners = List.copyOf(listeners);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }

  private List<MeiSlot> buildInputSlots (CraftingEntry entry) {
    var ingredients = entry.getInputs();
    var inputSlots = new ArrayList<MeiSlot>();

    if (entry.shaped()) {
      int width = entry.width();
      int height = entry.height();

      int offsetX = (3 - width) / 2;
      int offsetY = (3 - height) / 2;

      for (int row = 0; row < 3; row++) {
        for (int col = 0; col < 3; col++) {
          int recipeCol = col - offsetX;
          int recipeRow = row - offsetY;

          var res = MeiResource.EMPTY;

          if (
            recipeCol >= 0 && recipeCol < width
              && recipeRow >= 0 && recipeRow < height
          ) {
            int idx = recipeRow * width + recipeCol;

            if (idx < ingredients.size()) {
              res = ingredients.get(idx);
            }
          }

          inputSlots.add(res.buildMeiSlot(new Vec2(
            CRAFTING_GRID_TOPLEFT_X + (col * 18),
            CRAFTING_GRID_TOPLEFT_Y + (row * 18)
          )));
        }
      }
    }
    else {
      for (int i = 0; i < 9; i++) {
        var res = i < ingredients.size()
          ? ingredients.get(i)
          : MeiResource.EMPTY;

        inputSlots.add(res.buildMeiSlot(new Vec2(
          CRAFTING_GRID_TOPLEFT_X + ((i % 3) * 18),
          CRAFTING_GRID_TOPLEFT_Y + ((i / 3) * 18)
        )));
      }
    }

    return List.copyOf(inputSlots);
  }

  private MeiSlot buildOutputSlot (CraftingEntry entry) {
    var topLeft = new Vec2(
      CRAFTING_OUTPUT_TOPLEFT_X, CRAFTING_OUTPUT_TOPLEFT_Y
    );

    var out = entry.getOutputs();
    var stack = out.isEmpty() ? ItemStack.EMPTY : out.get(0);

    return new ItemMeiSlot(topLeft, stack);
  }
}
