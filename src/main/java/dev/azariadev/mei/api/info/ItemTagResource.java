package dev.azariadev.mei.api.info;

import dev.azariadev.mei.api.gui.components.MeiSlot;
import dev.azariadev.mei.api.gui.components.TagMeiSlot;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.types.Rect;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class ItemTagResource implements MeiResource {
  private final TagKey<Item> _tag;
  private final List<ItemStackResource> _items;

  public ItemTagResource (TagKey<Item> tag) {
    _tag = tag;

    _items = P.getItemsFromItemTag(tag).stream()
      .map(it -> new ItemStackResource(it, null, 1))
      .toList();
  }

  private ItemTagResource (TagKey<Item> tag, List<ItemStackResource> items) {
    _tag = tag;
    _items = items;
  }

  public TagKey<Item> tag () {
    return _tag;
  }

  @Override
  public MeiResource copy () {
    return new ItemTagResource(
      _tag, _items.stream().map(ItemStackResource::copy).toList()
    );
  }

  @Override
  public List<ItemStackResource> getStacks () {
    return _items;
  }

  @Override
  public boolean test (@Nullable ItemStack stack) {
    return stack != null
      && !stack.isEmpty()
      && stack.is(_tag);
  }

  @Override
  public MeiSlot buildMeiSlot (Rect bounds) {
    return new TagMeiSlot(bounds, _tag);
  }
}
