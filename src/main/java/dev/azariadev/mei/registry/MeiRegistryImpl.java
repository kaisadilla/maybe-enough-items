package dev.azariadev.mei.registry;

import dev.azariadev.mei.api.MeiProvider;
import dev.azariadev.mei.api.MeiRegistry;
import dev.azariadev.mei.info.InfoCategory;
import dev.azariadev.mei.info.InfoEntry;
import dev.azariadev.mei.types.LookupMode;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MeiRegistryImpl implements MeiRegistry, MeiProvider {
  private final List<InfoCategory> _categories;
  private final List<InfoEntry> _entries;
  private final HashMap<InfoCategory, List<ItemStack>> _workstations;

  public MeiRegistryImpl () {
    _categories = new ArrayList<>();
    _entries = new ArrayList<>();
    _workstations = new HashMap<>();
  }

  @Override
  public void addInfoCategory (InfoCategory category) {
    _categories.add(category);
  }

  @Override
  public void addInfoWorkstation (InfoCategory category, ItemStack workstation) {
    _workstations
      .computeIfAbsent(category, c -> new ArrayList<>())
      .add(workstation);
  }

  @Override
  public void addInfoEntry (InfoEntry entry) {
    _entries.add(entry);
  }

  @Override
  public void bake () {
    // TODO: Nothing for now.
  }

  @Override
  public List<InfoCategory> categories () {
    return List.copyOf(_categories);
  }

  @Override
  public List<InfoEntry> getEntries (ItemStack item, LookupMode mode) {
    // TODO: This is a quick dirty implementation, replaced with baked recipes.

    List<InfoEntry> entries = new ArrayList<>();

    for (var entry : _entries) {
      switch (mode) {
        case PRODUCING -> {
          var outputs = entry.getOutputs();

          if (outputs.stream().anyMatch(it -> ItemStack.isSameItem(item, it))) {
            entries.add(entry);
          }
        }
        case USING -> {
          var inputs = entry.getInputs();

          if (inputs.stream().anyMatch(ing -> ing.test(item))) {
            entries.add(entry);
          }
        }
        case ABOUT -> {
        }
      }
    }

    return entries;
  }
}
