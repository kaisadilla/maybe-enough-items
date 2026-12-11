package dev.azariadev.mei.gui.components;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.gui.elements.Widget;
import dev.azariadev.mei.gui.elements.WithTooltip;
import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.port.GuiDraw;
import dev.azariadev.mei.port.P;
import dev.azariadev.mei.types.Rect;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class InfoPanelTab extends Widget implements WithTooltip {
  public static final int TAB_TEX_LEFT_X = 9;
  public static final int TAB_TEX_CENTER_X = 13;
  public static final int TAB_TEX_RIGHT_X = 14;
  public static final int TAB_TEX_END_X = 18;
  public static final int TAB_TEX_TOP_Y = 0;
  public static final int TAB_TEX_CENTER_Y = 4;
  public static final int TAB_TEX_BOTTOM_Y = 5;
  public static final int TAB_TEX_END_Y = 9;
  public static final int TAB_TEX_ACTIVE_OFFSET_X = 9;
  public static final int PANEL_TEX_WIDTH = 256;
  public static final int PANEL_TEX_HEIGHT = 256;

  private static final ResourceLocation TEX_RECIPE_PANEL = P.getId(
    "mei", "textures/gui/recipe_panel.png"
  );

  private final InfoCategory _category;
  private boolean _isActive;
  private @Nullable Runnable _onClick;

  private final List<Component> _tooltip;

  public InfoPanelTab (Rect bounds, InfoCategory category) {
    super(bounds, category.name());

    _category = category;

    var tooltip = new ArrayList<Component>();
    tooltip.add(category.name().copy().withStyle(ChatFormatting.DARK_GREEN));

    if (P.showAdvancedItemTooltips()) {
      tooltip.add(
        P.withInternalNameStyle(Component.literal(category.id().toString()))
      );
    }

    if (Config.displayModsInTooltips()) {
      tooltip.add(getModNameTooltip(category));
    }

    _tooltip = List.copyOf(tooltip);
  }

  public void setClickHandler (@Nullable Runnable handler) {
    _onClick = handler;
  }

  public void setActive (boolean val) {
    if (val == _isActive) return;

    _isActive = val;
  }

  @Override
  protected void renderWidget (
    GuiGraphics g, int mouseX, int mouseY, float partialTick
  ) {
    int leftX = TAB_TEX_LEFT_X;
    int centerX = TAB_TEX_CENTER_X;
    int rightX = TAB_TEX_RIGHT_X;
    int endX = TAB_TEX_END_X;
    var tabTexScreenBounds = bounds();

    if (_isActive) {
      leftX += TAB_TEX_ACTIVE_OFFSET_X;
      centerX += TAB_TEX_ACTIVE_OFFSET_X;
      rightX += TAB_TEX_ACTIVE_OFFSET_X;
      endX += TAB_TEX_ACTIVE_OFFSET_X;
    }
    else {
      tabTexScreenBounds =
        tabTexScreenBounds.moveTopBy(InfoPanel.ACTIVE_TAB_TOP_OFFSET);
    }

    GuiDraw.drawTextureNineSliced(
      g,
      TEX_RECIPE_PANEL,
      tabTexScreenBounds,
      leftX, centerX, rightX, endX,
      TAB_TEX_TOP_Y, TAB_TEX_CENTER_Y, TAB_TEX_BOTTOM_Y, TAB_TEX_END_Y,
      PANEL_TEX_WIDTH, PANEL_TEX_HEIGHT
    );

    GuiDraw.renderItem(
      g, _category.icon(), bounds().left() + 5, bounds().top() + 9
    );
  }

  @Override
  public List<Component> getTooltip (int mouseX, int mouseY) {
    if (!isHovered) return List.of();

    return _tooltip;
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }

  @Override
  public void onClick (double pMouseX, double pMouseY) {
    System.out.println("Clicked ! " + _onClick);
    if (_onClick != null) _onClick.run();
  }

  private static Component getModNameTooltip (InfoCategory category) {
    var modId = category.id().getNamespace();

    var modName = ModList.get()
      .getModContainerById(modId)
      .map(c -> c.getModInfo().getDisplayName())
      .orElse(modId);

    return P.withModNameStyle(Component.literal(modName));
  }
}
