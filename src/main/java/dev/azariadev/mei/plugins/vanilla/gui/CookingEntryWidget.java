package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.gui.textures.Texture;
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

  private static final Vec2 INPUT_TOPLEFT = new Vec2(6, 10);
  private static final Vec2 OUTPUT_TOPLEFT = new Vec2(62 + 4, 6 + 4);

  private static final ResourceLocation TEX_BG =
    P.getId("mei", "textures/gui/info_cooking.png");

  private static final Texture ARROW_TEX = new Texture(
    TEX_BG, 94, 0, 24, 17, 128, 128
  );
  private static final Rect ARROW_BG = ARROW_TEX.bounds(new Vec2(30, 10));

  private static final Texture FIRE_TEX = new Texture(
    TEX_BG, 94, 17, 14, 14, 128, 128
  );
  private static final Rect FIRE_BG = FIRE_TEX.bounds(new Vec2(8, 30));

  private final List<Renderable> _renderables;
  private final List<GuiEventListener> _listeners;

  public CookingEntryWidget (Rect bounds, CookingEntry entry) {
    super(bounds);

    var cookingTime = P.ticksToSeconds(entry.cookingTime());

    Renderable bg = (g, ctx) -> GuiDraw.drawTexture(
      g,
      TEX_BG,
      bounds().fromZero(),
      0, 0,
      bounds().width(), bounds().height(),
      128, 128
    );

    var arrow = new AnimatedVisualElement(
      ARROW_TEX, ARROW_BG, cookingTime, true, false, false
    );

    var fire = new AnimatedVisualElement(
      FIRE_TEX, FIRE_BG, FIRE_DURATION, false, true, true
    );

    var inputSlot = entry.input().buildMeiSlot(INPUT_TOPLEFT);
    var outputSlot = new ItemMeiSlot(OUTPUT_TOPLEFT, entry.output());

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
