package dev.azariadev.mei.api.info;

import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.api.gui.components.ItemMeiSlot;
import dev.azariadev.mei.api.gui.components.MeiSlot;
import dev.azariadev.mei.api.types.Rect;
import it.unimi.dsi.fastutil.Hash;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Represents a regular Minecraft item stack, with its item type, NBT data and
 * amount.
 */
public class ItemStackResource implements MeiResource {
  private final @Nullable Item _item;
  private final @Nullable CompoundTag _nbt;
  private final int _amount;

  public ItemStackResource (
    @Nullable Item item, @Nullable CompoundTag nbt, int amount
  ) {
    _item = item;
    _nbt = nbt == null ? null : nbt.copy();
    _amount = amount;
  }

  public ItemStackResource (ItemStack stack) {
    this(stack, stack.getCount());
  }

  public ItemStackResource (ItemStack stack, int amount) {
    this(stack.getItem(), stack.getTag(), amount);
  }

  public ItemStackResource (Item item) {
    this(item, null, 1);
  }

  public @Nullable Item item () {
    return _item;
  }

  public @Nullable CompoundTag nbt () {
    return _nbt;
  }

  public long amount () {
    return _amount;
  }

  @Override
  public ItemStackResource copy () {
    return new ItemStackResource(_item, _nbt, _amount);
  }

  public ItemStack toVanillaStack () {
    if (isEmpty()) return ItemStack.EMPTY;

    var stack = new ItemStack(_item, _amount);
    if (_nbt != null) stack.setTag(_nbt);

    return stack;
  }

  @Override
  public List<ItemStackResource> getStacks () {
    return List.of(this);
  }

  @Override
  public boolean isEmpty () {
    return this == MeiResource.EMPTY
      || _amount <= 0
      || _item == Items.AIR
      || _item == null;
  }

  @Override
  public boolean test (@Nullable ItemStack stack) {
    if (stack == null) return false;
    if (isEmpty()) return false;

    return _item == stack.getItem();
  }

  @Override
  public MeiSlot buildMeiSlot (Rect bounds) {
    return new ItemMeiSlot(bounds, toVanillaStack());
  }

  /**
   * Returns true if the item stack given is equal to this one for the purposes
   * of indexing. This comparison returns true if both stacks are of the same
   * item.
   */
  public boolean isIndexEqualTo (MeiRegistry registry, ItemStackResource other) {
    for (var comparison : registry.indexComparisons()) {
      if (!comparison.areEqual(this, other)) return false;
    }

    return true;
  }

  public int getIndexHashCode (MeiRegistry registry) {
    int hash = 0;

    for (var comparison : registry.indexComparisons()) {
      hash = (31 * hash) + comparison.getHash(this);
    }

    return hash;
  }

  public static class HashStrategy implements Hash.Strategy<ItemStackResource> {
    private final MeiRegistry _registry;

    public HashStrategy (MeiRegistry currentRegistry) {
      _registry = currentRegistry;
    }

    @Override
    public boolean equals (ItemStackResource a, ItemStackResource b) {
      if (a == b) return true;
      if (a == null || b == null) return false;

      return a.isIndexEqualTo(_registry, b);
    }

    @Override
    public int hashCode (ItemStackResource res) {
      return res == null ? 0 : res.getIndexHashCode(_registry);
    }
  }
}
