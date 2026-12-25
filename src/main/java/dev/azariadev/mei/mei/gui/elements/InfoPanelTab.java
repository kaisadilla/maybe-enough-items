package dev.azariadev.mei.mei.gui.elements;

import dev.azariadev.mei.Config;
import dev.azariadev.mei.api.Mei;
import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.RenderContext;
import dev.azariadev.mei.api.gui.components.Widget;
import dev.azariadev.mei.api.gui.tooltip.MeiTooltip;
import dev.azariadev.mei.api.info.InfoCategory;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.mei.screen.screens.InfoScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class InfoPanelTab extends Widget {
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
    "mei", "textures/gui/background.png"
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
  protected void renderWidget (GuiGraphics g, RenderContext ctx) {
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

    GuiDraw.renderFakeItem(
      g,
      _category.icon(),
      bounds().left() + 5,
      bounds().top() + (_isActive ? 7 : 9)
    );
  }

  @Override
  public MeiTooltip getTooltip (int mouseX, int mouseY) {
    if (!isHovered) return MeiTooltip.EMPTY;

    return MeiTooltip.simple(_tooltip);
  }

  @Override
  protected void updateWidgetNarration (NarrationElementOutput out) {

  }

  @Override
  public void onClick (int btn, double x, double y) {
    if (btn == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
      if (_onClick != null) _onClick.run();
    }
    else if (btn == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
      var entries = Mei.registry().getEntriesForCategory(_category);

      var screen = Minecraft.getInstance().screen;

      if (screen instanceof InfoScreen infoScreen) {
        infoScreen.update(entries);
      }
      else if (screen != null) {
        Minecraft.getInstance().setScreen(new InfoScreen(screen, entries));
      }
    }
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
