package dev.azariadev.mei.plugins.vanilla;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.info.ItemStackResource;
import dev.azariadev.mei.api.info.ItemTagResource;
import dev.azariadev.mei.api.info.MeiResource;
import dev.azariadev.mei.api.registry.MeiIngredientConverter;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.MultiItemValue;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

public class IngredientConverter implements MeiIngredientConverter<Ingredient> {
  private static final Logger LOGGER = LogUtils.getLogger();

  @Override
  public MeiResource convert (Ingredient ingredient) {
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
        resources.add(new ItemTagResource(tag));
      }
      else if (val instanceof MultiItemValue) {

      }
      else {
        LOGGER.error(
          "Unidentified ingredient value type: {}.", val.getClass().getName()
        );

        // TODO: fallback - use getItems() and make a list out of them.
      }
    }

    // TODO: If resources.size() == 1, return it, else return a listresource.

    var stacks = ingredient.getItems();

    return new ItemStackResource(
      stacks.length > 0 ? stacks[0] : ItemStack.EMPTY
    );
  }
}
