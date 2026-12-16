package dev.azariadev.mei.api.info;

import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A MeiResource represents a resource of any type. MeiResources are the basic
 * unit of MEI's info system. An example of a MeiResource is an ingredient in
 * a vanilla's recipe.
 */
public interface MeiResource {
  MeiResource EMPTY = new ItemStackResource(null, null, 1);

  MeiResource copy ();

  /**
   * Returns all different stacks that represent variations of this ingredient.
   * For example, for an ItemStackIngredient this would be the ItemStack it
   * represents, while for a TagIngredient this would be all items that have
   * that tag.
   */
  List<ItemStackResource> getStacks();

  /**
   * Returns true if this ingredient is empty. Classes implementing
   * MeiIngredient should not override this method, as there's already one
   * prototype of an empty ingredient (an ItemStackMeiIngredient with the empty
   * stack, accessible through {@link EMPTY}) and there isn't a need for
   * a different one.
   */
  default boolean isEmpty () {
    return false;
  }

  /**
   * Returns true if the stack given matches this resource.
   */
  boolean test (@Nullable ItemStack stack);
}
