package dev.azariadev.mei.mei.assets;


import com.google.gson.JsonElement;
import dev.azariadev.mei.JsonHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * An entry is either the definition of an item, or a string, prefixed with
 * ":group:", containing the id of a group.
 */
public sealed interface TabMember
  permits TabMember.Item, TabMember.Group
{
  record Item (ItemDef item) implements TabMember {}
  record Group (ResourceLocation id) implements TabMember {}

  String GROUP_PREFIX = ":group:";

  static TabMember parse (JsonElement element) {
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