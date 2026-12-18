package dev.azariadev.mei.api.info;

import dev.azariadev.mei.api.gui.components.ListMeiSlot;
import dev.azariadev.mei.api.gui.components.MeiSlot;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ListResource implements MeiResource {
  private final List<MeiResource> _resources;

  public ListResource (List<MeiResource> resources) {
    _resources = List.copyOf(resources);
  }

  public List<MeiResource> resources () {
    return _resources;
  }

  @Override
  public MeiResource copy () {
    return new ListResource(
      _resources.stream().map(MeiResource::copy).toList()
    );
  }

  @Override
  public List<ItemStackResource> getStacks () {
    var stacks = new ArrayList<ItemStackResource>();

    for (var res : _resources) {
      stacks.addAll(res.getStacks());
    }

    return stacks;
  }

  @Override
  public boolean test (@Nullable ItemStack stack) {
    if (stack == null) return false;
    if (stack.isEmpty()) return false;

    for (var res : _resources) {
      if (res.test(stack)) return true;
    }

    return false;
  }

  @Override
  public MeiSlot buildMeiSlot (Rect bounds) {
    return new ListMeiSlot(
      bounds,
      getStacks().stream().map(ItemStackResource::toVanillaStack).toList()
    );
  }
}
