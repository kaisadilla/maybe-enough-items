package dev.azariadev.mei.screen;

import dev.azariadev.mei.gui.components.RecipePanel;
import dev.azariadev.mei.types.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Recipe;

import java.util.List;

public class RecipeScreen extends Screen implements MeiOverlayTarget {
  private final Screen _prevScreen;
  private final List<Recipe> _recipes;

  private final RecipePanel _panel;

  public RecipeScreen (Screen parent, List<Recipe> recipes) {
    super(Component.translatable("mei.screen.recipe.title"));

    _prevScreen = parent;
    _recipes = recipes;
    _panel = new RecipePanel(recipes);
  }

  @Override
  protected void init () {
    super.init();

    var btn = Button.builder(Component.literal("Recipes: " + _recipes.size()), b -> {}).build();

    btn.setX(25);
    btn.setY(25);
    btn.setWidth(200);
    btn.setHeight(50);

    _panel.moveTo(new Rect(200, 200, 400, 400));

    addRenderableWidget(btn);
    addRenderableWidget(_panel);
  }

  @Override
  public void onClose () {
    minecraft.setScreen(_prevScreen);
  }

  @Override
  public boolean isPauseScreen () {
    return false;
  }

  @Override
  public boolean rendersAtlas () {
    return true;
  }

  @Override
  public Rect getGuiRect () {
    return new Rect((width / 2) - 1, (height / 2) - 1, 2, 2);
  }

  @Override
  public void render (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    renderBackground(g);

    super.render(g, mouseX, mouseY, partialTick);
  }
}
