package dev.azariadev.mei.plugins.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.ItemTagResource;
import dev.azariadev.mei.api.info.ListResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.port.P;
import dev.azariadev.mei.api.registry.MeiIngredientConverter;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.MultiItemValue;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class IngredientConverter implements MeiIngredientConverter<Ingredient> {
  private static final Logger LOGGER = LogUtils.getLogger();

  @Override
  public MeiResource convert (Ingredient ingredient) {
    if (ingredient.isEmpty()) return MeiResource.EMPTY;

    var vals = ingredient.values;

    List<MeiResource> resources = new ArrayList<>();

    for (var val : vals) {
      if (val instanceof Ingredient.ItemValue) {
        // ItemValue's implementation only returns one item, but since it
        // returns a list we don't make assumptions.
        val.getItems().stream()
          .map(ItemStackResource::new)
          .forEach(resources::add);
      }
      else if (val instanceof Ingredient.TagValue tagValue) {
        var tag = tagValue.tag;

        var items = P.getItemsFromItemTag(tag);
        if (items.size() == 1) {
          resources.add(new ItemStackResource(items.get(0), null, 1));
        }
        else {
          resources.add(new ItemTagResource(tag));
        }
      }
      else if (val instanceof MultiItemValue multiItemValue) {
        multiItemValue.getItems().stream()
          .map(ItemStackResource::new)
          .forEach(resources::add);
      }
      else {
        LOGGER.error(
          "Unidentified ingredient value type: {}.", val.getClass().getName()
        );

        // As a fallback, we add the item stacks it produces as regular item
        // stack resources.
        val.getItems().stream()
          .map(ItemStackResource::new)
          .forEach(resources::add);
      }
    }

    if (resources.size() == 1) {
      return resources.get(0);
    }
    else {
      return new ListResource(resources);
    }
  }
}
