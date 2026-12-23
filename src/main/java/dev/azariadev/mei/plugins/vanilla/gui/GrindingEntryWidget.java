package dev.azariadev.mei.plugins.vanilla.gui;

import dev.azariadev.mei.api.gui.components.Box;
import dev.azariadev.mei.api.gui.components.EntryWidget;
import dev.azariadev.mei.api.gui.components.Renderable;
import dev.azariadev.mei.api.types.Rect;
import dev.azariadev.mei.plugins.vanilla.info.GrindingEntry;
import net.minecraft.client.gui.components.events.GuiEventListener;

import java.util.List;

public class GrindingEntryWidget extends Box implements EntryWidget {
  public GrindingEntryWidget (Rect bounds, GrindingEntry entry) {
    super(bounds);
  }

  @Override
  public List<? extends Renderable> renderables () {
    return List.of();
  }

  @Override
  public List<? extends GuiEventListener> eventListeners () {
    return List.of();
  }
}
