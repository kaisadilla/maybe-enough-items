package dev.azariadev.mei.api.gui.tooltip;

import com.mojang.datafixers.util.Either;
import dev.azariadev.mei.api.gui.GuiDraw;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.ArrayList;
import java.util.List;

public class MeiTooltip {
  public static final MeiTooltip EMPTY = new MeiTooltip(List.of());

  private final List<Either<Component, TooltipComponent>> _components;

  public MeiTooltip () {
    _components = new ArrayList<>();
  }

  private MeiTooltip (List<Either<Component, TooltipComponent>> components) {
    _components = new ArrayList<>(components);
  }

  public static MeiTooltip complex (
    List<Either<Component, TooltipComponent>> components
  ) {
    return new MeiTooltip(components);
  }

  public static MeiTooltip simple (List<Component> components) {
    return new MeiTooltip(
      components.stream()
        .<Either<Component, TooltipComponent>>map(c -> Either.left(c))
        .toList()
    );
  }

  public List<Either<Component, TooltipComponent>> elements () {
    return _components;
  }

  public void add (Component component) {
    _components.add(Either.left(component));
  }

  public void add (TooltipComponent component) {
    _components.add(Either.right(component));
  }

  public void add (List<Component> components) {
    for (var c : components) {
      add(c);
    }
  }

  public void addComplex (List<TooltipComponent> components) {
    for (var c : components) {
      add(c);
    }
  }

  public void addAt (int index, Component component) {
    _components.add(index, Either.left(component));
  }

  public void addAt (int index, TooltipComponent component) {
    _components.add(index, Either.right(component));
  }

  public void prepend (Component component) {
    addAt(0, component);
  }

  public void prepend (TooltipComponent component) {
    addAt(0, component);
  }

  public boolean isEmpty () {
    return _components.isEmpty();
  }

  public void draw (GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    if (isEmpty()) return;

    // Has at least one custom component.
    if (_components.stream().anyMatch(el -> el.right().isPresent())) {
      GuiDraw.renderComplexTooltip(g, _components, mouseX, mouseY);
    }
    else {
      List<Component> components = _components.stream()
        .map(el -> el.left().orElseThrow())
        .toList();

      GuiDraw.renderTooltip(g, components, mouseX, mouseY);
    }
  }
}
