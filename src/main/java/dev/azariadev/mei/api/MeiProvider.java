package dev.azariadev.mei.api;

import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.info.InfoEntry;
import dev.azariadev.mei.types.LookupMode;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface MeiProvider {
  /**
   * Returns all categories registered in the registry.
   */
  List<InfoCategory> categories ();

  /**
   * Returns all entries related to the item stack given.
   * @param item The item stack to use as a reference.
   * @param mode The manner in which entries will be selected.
   */
  List<InfoEntry> getEntries (ItemStack item, LookupMode mode);
}
