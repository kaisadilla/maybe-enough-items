package dev.azariadev.mei.api.info;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class ItemTagResource implements MeiResource {
  private final TagKey<Item> _tag;
  private final List<ItemStackResource> _items;

  public ItemTagResource (TagKey<Item> tag) {
    _tag = tag;

    var registryTags = ForgeRegistries.ITEMS.tags();
    if (registryTags == null) {
      _items = List.of();
    }
    else {
      _items = registryTags
        .getTag(tag)
        .stream()
        .map(it -> new ItemStackResource(it, null, 1))
        .toList();
    }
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
    for (var it : _items) {
      if (it.test(stack)) return true;
    }

    return false;
  }
}
