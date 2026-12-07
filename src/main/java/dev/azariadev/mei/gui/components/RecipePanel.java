package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.types.Rect;
import dev.azariadev.mei.util.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

public class RecipePanel
  extends AbstractContainerEventHandler
  implements Renderable, GuiEventListener, NarratableEntry
{
  // TODO: Move to resource pack.
  public static final int PANEL_WIDTH = 352;
  public static final int PANEL_HEIGHT = 512;

  public static final int PANEL_OFFSET_X = 0;
  public static final int PANEL_OFFSET_Y = 0;
  public static final int PANEL_LEFT_X = 0;
  public static final int PANEL_CENTER_X = 4;
  public static final int PANEL_RIGHT_X = 5;
  public static final int PANEL_END_X = 9;
  public static final int PANEL_TOP_Y = 0;
  public static final int PANEL_CENTER_Y = 4;
  public static final int PANEL_BOTTOM_Y = 5;
  public static final int PANEL_END_Y = 9;
  public static final int PANEL_TEX_WIDTH = 256;
  public static final int PANEL_TEX_HEIGHT = 256;

  private static final ResourceLocation TEX_RECIPE_PANEL =
    ResourceLocation.fromNamespaceAndPath(
      "mei", "textures/gui/recipe_panel.png"
    );

  private List<Recipe> _recipes;

  private Rect _bounds = Rect.EMPTY;

  public RecipePanel (List<Recipe> recipes) {
    _recipes = recipes;
  }

  public void moveTo (Rect bounds) {
    _bounds = bounds;
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    if (_bounds.isEmpty()) return;

    GuiDraw.fill(g, _bounds, 0x6000ffff);

    GuiDraw.drawTextureNineSliced(
      g,
      TEX_RECIPE_PANEL,
      _bounds,
      PANEL_LEFT_X, PANEL_CENTER_X, PANEL_RIGHT_X, PANEL_END_X,
      PANEL_TOP_Y, PANEL_CENTER_Y, PANEL_BOTTOM_Y, PANEL_END_Y,
      PANEL_TEX_WIDTH, PANEL_TEX_HEIGHT
    );
  }

  @Override
  public List<? extends GuiEventListener> children () {
    return List.of();
  }

  @Override
  public NarrationPriority narrationPriority () {
    return NarrationPriority.FOCUSED;
  }

  @Override
  public void updateNarration (NarrationElementOutput out) {

  }
}
