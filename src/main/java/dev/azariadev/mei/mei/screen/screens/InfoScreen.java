package dev.azariadev.mei.mei.screen.screens;

import dev.azariadev.mei.api.info.InfoEntry;
import dev.azariadev.mei.api.screen.MeiOverlayTarget;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.gui.elements.InfoPanel;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class InfoScreen extends Screen implements MeiOverlayTarget {
  public static final int PANEL_WIDTH = 176;
  public static final int PANEL_HEIGHT = 268;

  private final Screen _prevScreen;
  private List<InfoEntry> _recipes;

  private InfoPanel _panel;

  public InfoScreen (Screen parent, List<InfoEntry> recipes) {
    super(Component.translatable("mei.screen.recipe.title"));

    _prevScreen = parent;
    _recipes = recipes;
    _panel = new InfoPanel(recipes);
  }

  /**
   * Updates the recipe screen with a new set of recipes, without creating a
   * new screen.
   * @param recipes
   */
  public void update (List<InfoEntry> recipes) {
    removeWidget(_panel);

    _recipes = recipes;
    _panel = new InfoPanel(recipes);
    init();
  }

  public Screen getPrevScreen () {
    return _prevScreen;
  }

  @Override
  protected void init () {
    super.init();

    //var btn = Button.builder(
    //  Component.literal("Tabs: " + Mei.registry().categories()), b -> {}
    //).build();
//
    //btn.setX(25);
    //btn.setY(25);
    //btn.setWidth(200);
    //btn.setHeight(50);
//
    int centerX = width / 2;
    int centerY = height / 2;

    _panel.moveTo(new Rect(
      centerX - (PANEL_WIDTH / 2),
      centerY - (PANEL_HEIGHT / 2),
      centerX + (PANEL_WIDTH / 2),
      centerY + (PANEL_HEIGHT / 2)
    ));

    //addRenderableWidget(btn);
    addRenderableWidget(_panel);
  }

  @Override
  public void onClose () {
    if (minecraft != null) minecraft.setScreen(_prevScreen);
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
