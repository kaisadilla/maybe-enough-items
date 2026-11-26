package dev.azariadev.mei.dtos;


import com.google.gson.JsonElement;
import dev.azariadev.mei.JsonHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * An entry is either the definition of an item, or a string, prefixed with
 * ":group:", containing the id of a group.
 */
public sealed interface EntryDef permits EntryDef.Item, EntryDef.Group {
  record Item (ItemDef item) implements EntryDef {}
  record Group (ResourceLocation id) implements EntryDef {}

  String GROUP_PREFIX = ":group:";

  static EntryDef parse (JsonElement element) {
    if (
      element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
    ) {
      var val = JsonHelper.asString(element);

      if (val.startsWith(GROUP_PREFIX)) {
        var groupId = val.substring(GROUP_PREFIX.length());
        return new Group(JsonHelper.parseId(groupId));
      }
    }

    return new Item(ItemDef.parse(element));
  }
}