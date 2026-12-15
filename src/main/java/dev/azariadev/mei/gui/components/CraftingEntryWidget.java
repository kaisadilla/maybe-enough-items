package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.ItemMeiSlot;
import dev.azariadev.mei.api.gui.components.MeiSlot;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.info.CraftingEntry;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.types.Vec2;
import net.minecraft.client.Minecraft;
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
  private static final int CRAFTING_OUTPUT_TOPLEFT_X = 97 + 3;
  private static final int CRAFTING_OUTPUT_TOPLEFT_Y = 21 + 3;

  private final Renderable _bg;
  private final List<MeiSlot> _inputSlots;
  private final MeiSlot _outputSlot;

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  private static final ResourceLocation TEX_BG =
    ResourceLocation.fromNamespaceAndPath(
      "mei", "textures/gui/info_crafting.png"
    );

  public CraftingEntryWidget (Rect bounds, CraftingEntry entry) {
    super(bounds);

    _bg = (g, ctx) -> GuiDraw.drawTexture(g, TEX_BG, bounds().fromZero());
    _inputSlots = buildInputSlots(entry);
    _outputSlot = buildOutputSlot(entry);

    List<Renderable> children = new ArrayList<>(_inputSlots.size() + 1);
    children.add(_bg);
    children.addAll(_inputSlots);
    children.add(_outputSlot);

    List<GuiEventListener> listeners = new ArrayList<>(_inputSlots.size() + 1);
    listeners.addAll(_inputSlots);
    listeners.add(_outputSlot);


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

  private static ItemStack getDisplayStack (MeiResource resource) {
    var alts = resource.getStacks();

    return alts.isEmpty() ? ItemStack.EMPTY : alts.get(0).toVanillaStack();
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

          var stack = ItemStack.EMPTY;

          if (
            recipeCol >= 0 && recipeCol < width
              && recipeRow >= 0 && recipeRow < height
          ) {
            int idx = recipeRow * width + recipeCol;

            if (idx < ingredients.size()) {
              stack = getDisplayStack(ingredients.get(idx));
            }
          }

          inputSlots.add(new ItemMeiSlot(
            new Vec2(
              CRAFTING_GRID_TOPLEFT_X + (col * 18),
              CRAFTING_GRID_TOPLEFT_Y + (row * 18)
            ),
            stack
          ));
        }
      }
    }
    else {
      for (int i = 0; i < 9; i++) {
        var stack = i < ingredients.size()
          ? getDisplayStack(ingredients.get(i))
          : ItemStack.EMPTY;

        inputSlots.add(new ItemMeiSlot(
          new Vec2(
            CRAFTING_GRID_TOPLEFT_X + ((i % 3) * 18),
            CRAFTING_GRID_TOPLEFT_Y + ((i / 3) * 18)
          ),
          stack
        ));
      }
    }

    return List.copyOf(inputSlots);
  }

  private MeiSlot buildOutputSlot (CraftingEntry entry) {
    var topLeft = new Vec2(
      CRAFTING_OUTPUT_TOPLEFT_X, CRAFTING_OUTPUT_TOPLEFT_Y
    );

    var lvl = Minecraft.getInstance().level;
    if (lvl == null) return MeiSlot.empty(topLeft);

    var out = entry.getOutputs();
    var stack = out.isEmpty() ? ItemStack.EMPTY : out.get(0);

    return new ItemMeiSlot(topLeft, stack);
  }
}
