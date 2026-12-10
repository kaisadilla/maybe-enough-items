package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.gui.elements.Widget;
import dev.azariadev.mei.types.Vec2;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.IShapedRecipe;

import java.util.ArrayList;
import java.util.List;

public class CraftingEntryWidget extends Widget {
  private record InputSlot (
    int col,
    int row,
    ItemStack itemStack
  ) {}

  // TODO: Derive this from CraftingEntry?
  private static final int WIDTH = 128;
  private static final int HEIGHT = 66;

  private static final int CRAFTING_GRID_TOPLEFT_X = 6;
  private static final int CRAFTING_GRID_TOPLEFT_Y = 6;

  private final List<InputSlot> _inputSlots;

  private static final ResourceLocation TEX_BG =
    ResourceLocation.fromNamespaceAndPath(
      "mei", "textures/gui/info_crafting.png"
    );

  public CraftingEntryWidget (Vec2 topLeft, CraftingRecipe recipe) {
    super(topLeft.asTopLeft(WIDTH, HEIGHT), Component.empty());

    var ingredients = recipe.getIngredients();
    var inputSlots = new ArrayList<InputSlot>();

    if (recipe instanceof IShapedRecipe<?> shaped) {
      int width = shaped.getRecipeWidth();
      int height = shaped.getRecipeHeight();

      int offsetX = (3 - width) / 2;
      int offsetY = (3 - height) / 2;

      for (int i = 0; i < ingredients.size(); i++) {
        int col = i % width;
        int row = i / width;

        var stack = getDisplayStack(ingredients.get(i));
        if (stack.isEmpty()) continue;

        inputSlots.add(new InputSlot(col + offsetX, row + offsetY, stack));
      }
    }
    else {
      int slot = 0;

      for (var ing : ingredients) {
        if (slot >= 9) break;

        var stack = getDisplayStack(ing);
        if (stack.isEmpty()) continue;

        inputSlots.add(new InputSlot(slot % 3, slot / 3, stack));

        slot++;
      }
    }

    _inputSlots = List.copyOf(inputSlots);
  }

  private static ItemStack getDisplayStack (Ingredient ingredient) {
    var alts = ingredient.getItems();

    return alts.length == 0 ? ItemStack.EMPTY : alts[0].copy();
  }

  @Override
  public int width () {
    return WIDTH;
  }

  @Override
  public int height () {
    return HEIGHT;
  }

  public void moveTo (Vec2 topLeft) {
    moveTo(topLeft.asTopLeft(WIDTH, HEIGHT));
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    GuiDraw.drawTexture(
      g, TEX_BG, bounds().left(), bounds().top(), WIDTH, HEIGHT
    );

    for (var slot : _inputSlots) {
      int x = bounds().left() + CRAFTING_GRID_TOPLEFT_X + (slot.col() * 18);
      int y = bounds().top() + CRAFTING_GRID_TOPLEFT_Y + (slot.row() * 18);

      GuiDraw.renderItem(g, slot.itemStack, x + 1, y + 1);
    }
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }
}
