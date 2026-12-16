package dev.azariadev.mei.mei.atlas;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.azariadev.mei.mei.assets.DataException;
import dev.azariadev.mei.mei.assets.ItemDef;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

/**
 * Represents one item that can be displayed in slots of the Item Atlas.
 */
public final class AtlasItem {
  private final ResourceLocation _itemId;
  private final ItemStack _stack;

  public AtlasItem (ResourceLocation itemId, ItemStack stack) {
    _itemId = itemId;
    _stack = stack.copy();
  }

  public static Optional<AtlasItem> from (ItemStack stack) {
    var itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
    if (itemId == null) return Optional.empty();

    return Optional.of(new AtlasItem(itemId, stack.copy()));
  }

  /**
   * Builds an AtlasItem from the information contained in the definition given.
   */
  public static AtlasItem from (ItemDef def) throws DataException {
    var it = ForgeRegistries.ITEMS.getValue(def.itemId());

    if (
      it == null
        || it == Items.AIR
        || def.itemId().equals(ForgeRegistries.ITEMS.getKey(it)) == false
    ) {
      throw new DataException("Unknown item '" + def.itemId() + "'");
    }

    var stack = new ItemStack(it, def.count());

    if (def.tag() != null) {
      try {
        stack.setTag(TagParser.parseTag(def.tag()));
      }
      catch (CommandSyntaxException ex) {
        throw new DataException(
          "Invalid NBT at creation time for item '" + def.itemId() + "'", ex
        );
      }
    }

    return new AtlasItem(def.itemId(), stack);
  }

  public ResourceLocation getId () {
    return _itemId;
  }

  public ItemStack getStack () {
    return _stack.copy();
  }
}