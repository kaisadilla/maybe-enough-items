package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.GuiDraw;
import dev.azariadev.mei.api.gui.components.*;
import dev.azariadev.mei.api.gui.textures.Texture;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.api.types.Vec2;
import dev.azariadev.mei.plugins.vanilla.info.AnvilEntry;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class AnvilEntryWidget extends Box implements EntryWidget {
  /**
   * The duration of one rotation of repair entries, in seconds.
   */
  private static final double ROTATION_DURATION = 1;

  private static final Texture TEX_BG = new Texture(
    P.getId("mei", "textures/gui/info_anvil.png"), 0, 0, 125, 30, 128, 32
  );

  private static final Vec2 TOOL = new Vec2(6, 6);
  private static final Vec2 RESOURCE = new Vec2(49, 6);
  private static final Vec2 OUTPUT = new Vec2(101, 6);

  private static final RandomSource RANDOM = RandomSource.create();

  private final AnvilEntry _entry;

  private long _lastRebuild;

  private final Renderable _bg;

  private final List<Renderable> _renderables = new ArrayList<>();
  private final List<GuiEventListener> _listeners = new ArrayList<>();

  public AnvilEntryWidget (Rect bounds, AnvilEntry entry) {
    super(bounds);

    _entry = entry;
    _lastRebuild = Util.getMillis();

    _bg = (g, ctx) -> GuiDraw.drawTexture(g, TEX_BG, bounds.fromZero());

    rebuild();
  }

  @Override
  public List<? extends Renderable> renderables () {
    return _renderables;
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return _listeners;
  }

  @Override
  public void render (GuiGraphics g, RenderContext ctx) {
    if (_entry.kind() == AnvilEntry.Kind.REPAIRING) {
      long now = Util.getMillis();

      if (((now - _lastRebuild) / 1000d) >= ROTATION_DURATION) {
        _lastRebuild = now;
        rebuild();
      }
    }

    super.render(g, ctx);
  }

  private void rebuild () {
    _renderables.clear();
    _listeners.clear();

    ItemStack input1;
    MeiResource input2;
    ItemStack output;

    var tool = _entry.tool();
    var resource = _entry.resource();
    var toolIt = tool.getStacks().get(0).item();
    if (toolIt == null) return;

    switch (_entry.kind()) {
      case REPAIRING -> {
        // An empty resource indicates this entry is for combining two damaged
        // items.
        if (resource.isEmpty()) {
          input1 = getRandomlyDamagedItem(toolIt);
          var t2 = getRandomlyDamagedItem(toolIt);
          input2 = new ItemStackResource(t2);
          output = P.combineItemsInAnvil(input1, t2);
        }
        else {
          input1 = getRandomlyDamagedItem(toolIt);
          input2 = resource;
          var t2 = input2.getStacks().get(0).toVanillaStack();
          output = P.repairInAnvil(input1, t2);
        }
      }
      case ENCHANTING -> {
        input1 = toolIt.getDefaultInstance().copy();
        input2 = resource;
        var t2 = input2.getStacks().get(0).toVanillaStack();
        output = P.enchantWithBook(input1, t2);
      }
      default -> {
        return;
      }
    }

    var i1 = new ItemMeiSlot(TOOL, input1);
    var i2 = input2.buildMeiSlot(RESOURCE);
    var out = new ItemMeiSlot(OUTPUT, output);

    _renderables.add(_bg);
    _renderables.add(i1);
    _renderables.add(i2);
    _renderables.add(out);

    _listeners.add(i1);
    _listeners.add(i2);
    _listeners.add(out);
  }

  /**
   * Given an item, returns a stack of that item with a random amount of damage.
   */
  private ItemStack getRandomlyDamagedItem (Item tool) {
    var stack = tool.getDefaultInstance().copy();
    var maxDmg = stack.getMaxDamage();
    if (maxDmg <= 0) return stack;

    int dmg = RANDOM.nextInt(maxDmg);
    stack.setDamageValue(dmg);

    return stack;
  }
}
