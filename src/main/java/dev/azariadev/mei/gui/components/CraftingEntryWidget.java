package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.gui.elements.Box;
import dev.azariadev.mei.gui.elements.Widget;
import dev.azariadev.mei.port.GuiDraw;
import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.types.Vec2;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.IShapedRecipe;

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
  private static final int CRAFTING_OUTPUT_TOPLEFT_X = 97 + 4;
  private static final int CRAFTING_OUTPUT_TOPLEFT_Y = 21 + 4;

  private final List<MeiSlot> _inputSlots;
  private final MeiSlot _outputSlot;

  private final List<Widget> _children;

  private static final ResourceLocation TEX_BG =
    ResourceLocation.fromNamespaceAndPath(
      "mei", "textures/gui/info_crafting.png"
    );

  public CraftingEntryWidget (Rect bounds, CraftingRecipe recipe) {
    super(bounds);

    _inputSlots = buildInputSlots(recipe);
    _outputSlot = buildOutputSlot(recipe);

    List<Widget> children = new ArrayList<>(_inputSlots.size() + 1);
    children.addAll(_inputSlots);
    children.add(_outputSlot);

    _children = List.copyOf(children);
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    renderInside(g, mouseX, mouseY, (localX, localY) -> {
      GuiDraw.drawTexture(g, TEX_BG, bounds().fromZero());
    });

    super.render(g, mouseX, mouseY, partialTick);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _children;
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return _children;
  }

  private static ItemStack getDisplayStack (Ingredient ingredient) {
    var alts = ingredient.getItems();

    return alts.length == 0 ? ItemStack.EMPTY : alts[0].copy();
  }

  private MeiSlot buildOutputSlot (CraftingRecipe recipe) {
    var topLeft = new Vec2(
      CRAFTING_OUTPUT_TOPLEFT_X, CRAFTING_OUTPUT_TOPLEFT_Y
    );

    var lvl = Minecraft.getInstance().level;
    if (lvl == null) return MeiSlot.empty(topLeft);

    var out = recipe.getResultItem(lvl.registryAccess());

    return new MeiSlot(topLeft, out);
  }

  private List<MeiSlot> buildInputSlots (CraftingRecipe recipe) {
    var ingredients = recipe.getIngredients();
    var inputSlots = new ArrayList<MeiSlot>();

    if (recipe instanceof IShapedRecipe<?> shaped) {
      int width = shaped.getRecipeWidth();
      int height = shaped.getRecipeHeight();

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

          inputSlots.add(new MeiSlot(
            new Vec2(
              CRAFTING_GRID_TOPLEFT_X + (col * 18) + 1,
              CRAFTING_GRID_TOPLEFT_Y + (row * 18) + 1
            ),
            stack
          ));
        }
      }
    }
    else {
      int slot = 0;

      for (int i = 0; i < 9; i++) {
        var stack = i < ingredients.size()
          ? getDisplayStack(ingredients.get(i))
          : ItemStack.EMPTY;

        inputSlots.add(new MeiSlot(
          new Vec2(
            CRAFTING_GRID_TOPLEFT_X + ((i % 3) * 18) + 1,
            CRAFTING_GRID_TOPLEFT_Y + ((i / 3) * 18) + 1
          ),
          stack
        ));
      }
    }

    return List.copyOf(inputSlots);
  }
}
