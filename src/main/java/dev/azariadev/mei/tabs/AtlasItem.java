package dev.azariadev.mei.tabs;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.azariadev.mei.dtos.DataException;
import dev.azariadev.mei.dtos.ItemDef;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Represents one item that can be displayed in slots of the Item Atlas.
 */
public final class AtlasItem {
  private final ResourceLocation _id;
  private final Item _item;
  private final ItemStack _stack;

  public AtlasItem (ResourceLocation _id, Item _item, ItemStack _stack) {
    this._id = _id;
    this._item = _item;
    this._stack = _stack.copy();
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

    return new AtlasItem(def.itemId(), it, stack);
  }

  public ResourceLocation getId () {
    return _id;
  }

  public Item getItem () {
    return _item;
  }

  public ItemStack getStack () {
    return _stack.copy();
  }
}