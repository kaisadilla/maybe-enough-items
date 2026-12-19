package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.gui.components.ItemMeiSlot;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.CookingEntry;
import dev.azariadev.mei.util.MinecraftFmt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public class CookingEntryWidget extends Box implements EntryWidget {
  private static final float FIRE_DURATION = 4F;

  private static final int INPUT_TOPLEFT_X = 6;
  private static final int INPUT_TOPLEFT_Y = 10;
  private static final int OUTPUT_TOPLEFT_X = 62 + 4;
  private static final int OUTPUT_TOPLEFT_Y = 6 + 4;

  private static final int TEX_ARROW_TOPLEFT_X = 94;
  private static final int TEX_ARROW_TOPLEFT_Y = 0;
  private static final int BG_ARROW_TOPLEFT_X = 30;
  private static final int BG_ARROW_TOPLEFT_Y = 10;
  private static final int ARROW_WIDTH = 24;
  private static final int ARROW_HEIGHT = 17;

  private static final int TEX_FIRE_TOPLEFT_X = 94;
  private static final int TEX_FIRE_TOPLEFT_Y = 17;
  private static final int BG_FIRE_TOPLEFT_X = 8;
  private static final int BG_FIRE_TOPLEFT_Y = 30;
  private static final int FIRE_WIDTH = 14;
  private static final int FIRE_HEIGHT = 14;

  private static final ResourceLocation TEX_BG =
    P.getId("mei", "textures/gui/info_cooking.png");

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  public CookingEntryWidget (Rect bounds, CookingEntry entry) {
    super(bounds);

    var cookingTime = entry.cookingTime();

    Renderable bg = (g, ctx) -> GuiDraw.drawTexture(
      g,
      TEX_BG,
      bounds().fromZero(),
      0, 0,
      bounds().width(), bounds().height(),
      128, 128
    );

    Renderable arrow = (g, ctx) -> {
      var prog = P.getAnimationProgressFromTicks(cookingTime);
      int filledWidth = (int)(ARROW_WIDTH * prog);

      GuiDraw.drawTexture(
        g,
        TEX_BG,
        BG_ARROW_TOPLEFT_X, BG_ARROW_TOPLEFT_Y,
        filledWidth, ARROW_HEIGHT,
        TEX_ARROW_TOPLEFT_X, TEX_ARROW_TOPLEFT_Y,
        filledWidth, ARROW_HEIGHT,
        128, 128
      );
    };

    Renderable fire = (g, ctx) -> {
      var prog = P.getAnimationProgressFromSeconds(FIRE_DURATION);
      int yOffset = (int)(FIRE_HEIGHT * prog);

      GuiDraw.drawTexture(
        g,
        TEX_BG,
        BG_FIRE_TOPLEFT_X, BG_FIRE_TOPLEFT_Y + yOffset,
        FIRE_WIDTH, FIRE_HEIGHT - yOffset,
        TEX_FIRE_TOPLEFT_X, TEX_FIRE_TOPLEFT_Y + yOffset,
        FIRE_WIDTH, FIRE_HEIGHT - yOffset,
        128, 128
      );
    };

    var inputSlot = entry.input().buildMeiSlot(
      new Vec2(INPUT_TOPLEFT_X, INPUT_TOPLEFT_Y)
    );

    var outputSlot = new ItemMeiSlot(
      new Vec2(OUTPUT_TOPLEFT_X, OUTPUT_TOPLEFT_Y),
      entry.output()
    );

    List<Renderable> renderables = new ArrayList<>();
    renderables.add(bg);
    renderables.add(arrow);
    renderables.add(fire);
    renderables.add(inputSlot);
    renderables.add(outputSlot);

    var xpAmount = entry.experience();
    if (xpAmount > 0f) {
      var xpString = Component.translatable(
        "mei.info.tab.widget.minecraft.smelting.xp",
        MinecraftFmt.format(entry.experience(), 2)
      );

      Renderable xp = (g, ctx) -> g.drawString(
        Minecraft.getInstance().font,
        xpString,
        31, 35,
        0xffffffff
      );

      renderables.add(xp);
    }

    _renderables = List.copyOf(renderables);
    _listeners = List.of(inputSlot, outputSlot);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }
}
