package dev.azariadev.mei.mei.registry;

import com.mojang.logging.LogUtils;
import dev.azariadev.mei.api.MeiWritableRegistry;
import dev.azariadev.mei.api.info.*;
import dev.azariadev.mei.api.registry.MeiIngredientConverter;
import dev.azariadev.mei.api.types.LookupMode;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.apache.commons.lang3.NotImplementedException;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.util.*;

public class MeiRegistryImpl implements MeiWritableRegistry {
  private static final Logger LOGGER = LogUtils.getLogger();

  private final List<InfoCategory> _categories;
  private final List<InfoEntry> _entries;
  private final HashMap<InfoCategory, List<ItemStack>> _workstations;
  private final HashMap<Class<? extends Ingredient>, MeiIngredientConverter<?>>
    _ingredientConverters;
  private final List<IndexComparison> _comparisons;

  private final Map<ItemStackResource, List<InfoEntry>> _byInput =
    new Object2ObjectOpenCustomHashMap<>(
      new ItemStackResource.HashStrategy(this)
    );

  private final Map<ItemStackResource, List<InfoEntry>> _byOutput =
    new Object2ObjectOpenCustomHashMap<>(
      new ItemStackResource.HashStrategy(this)
    );

  private final Map<InfoCategory, List<InfoEntry>> _byCategory =
    new HashMap<>();

  public MeiRegistryImpl () {
    _categories = new ArrayList<>();
    _entries = new ArrayList<>();
    _workstations = new HashMap<>();
    _ingredientConverters = new HashMap<>();
    _comparisons = new ArrayList<>();
  }

  @Override
  public <T extends Ingredient> void addIngredientConverter (
    Class<T> ingredientType, MeiIngredientConverter<T> converter
  ) {
    var old = _ingredientConverters.put(ingredientType, converter);
    if (old == null) return;

    LOGGER.info(
      "{} replaced {} as the MeiIngredientConverter for {}.",
      converter.getClass().getName(),
      old.getClass().getName(),
      ingredientType.getName()
    );
  }

  @Override
  public void addInfoCategory (InfoCategory category) {
    _categories.add(category);
  }

  @Override
  public void addWorkstation (InfoCategory category, ItemStack workstation) {
    _workstations
      .computeIfAbsent(category, c -> new ArrayList<>())
      .add(workstation);
  }

  @Override
  public void addInfoEntry (InfoEntry entry) {
    _entries.add(entry);
  }

  @Override
  public void addIndexComparison (IndexComparison comparison) {
    _comparisons.add(comparison);
  }

  @Override
  public void bake () {
    _byInput.clear();
    _byOutput.clear();
    _byCategory.clear();

    Map<InfoCategory, List<InfoEntry>> byCat = new HashMap<>();

    for (var entry : _entries) {
      var cat = entry.category();
      byCat.computeIfAbsent(cat, c -> new ArrayList<>()).add(entry);
    }

    var byInput =
      new Object2ObjectOpenCustomHashMap<ItemStackResource, Set<InfoEntry>>(
        new ItemStackResource.HashStrategy(this)
      );
    var byOutput =
      new Object2ObjectOpenCustomHashMap<ItemStackResource, Set<InfoEntry>>(
        new ItemStackResource.HashStrategy(this)
      );

    for (var cat : _categories) {
      var entries = byCat.get(cat);
      if (entries == null) continue;

      for (var entry : entries) {
        _byCategory.computeIfAbsent(cat, c -> new ArrayList<>()).add(entry);

        for (var resource : entry.getInputs()) {
          for (var stack : resource.getStacks()) {
            byInput
              .computeIfAbsent(stack.copy(), s -> new LinkedHashSet<>())
              .add(entry);

            System.out.println("Registered by input " + entry.id());
          }
        }

        for (var resource : entry.getOutputs()) {
          byOutput
            .computeIfAbsent(
              new ItemStackResource(resource), s -> new LinkedHashSet<>()
            )
            .add(entry);
        }
      }
    }

    for (var entry : byInput.object2ObjectEntrySet()) {
      _byInput.put(entry.getKey(), List.copyOf(entry.getValue()));
    }

    for (var entry : byOutput.object2ObjectEntrySet()) {
      _byOutput.put(entry.getKey(), List.copyOf(entry.getValue()));
    }
  }

  @Override
  public List<InfoCategory> categories () {
    return List.copyOf(_categories);
  }

  @Override
  public List<IndexComparison> indexComparisons () {
    return _comparisons;
  }

  @Override
  public @Nullable MeiResource convert (Ingredient ingredient) {
    if (ingredient instanceof MeiResource mi) return mi;

    for (
      Class<?> type = ingredient.getClass();
      type != null && Ingredient.class.isAssignableFrom(type);
      type = type.getSuperclass()
    ) {
      var conv = _ingredientConverters.get(type);

      if (conv != null) {
        return convertWithoutWarning(
          type.asSubclass(Ingredient.class), conv, ingredient
        );
      }
    }

    return null;
  }

  /**
   * The paradigm of boilerplate, a function that simply calls convert() while
   * promising Java that the generic type of the converter matches the type of
   * the ingredient we are feeding it. The kind of thing any decent type system
   * could just express naturally.
   */
  private static <T extends Ingredient> MeiResource convertWithoutWarning (
    Class<T> type, MeiIngredientConverter<?> converter, Ingredient ingredient
  ) {
    @SuppressWarnings("unchecked")
    MeiIngredientConverter<T> conv = (MeiIngredientConverter<T>) converter;

    return conv.convert(type.cast(ingredient));
  }

  @Override
  public List<InfoEntry> getEntriesForItem (ItemStack item, LookupMode mode) {
    var res = new ItemStackResource(item);

    return switch (mode) {
      case PRODUCING -> _byOutput.getOrDefault(res, List.of());
      case USING -> _byInput.getOrDefault(res, List.of());
      case ABOUT -> throw new NotImplementedException();
    };
  }

  @Override
  public List<InfoEntry> getEntriesForCategory (InfoCategory category) {
    return _byCategory.getOrDefault(category, List.of());
  }

  @Override
  public List<ItemStack> getWorkstations (InfoCategory category) {
    return _workstations.getOrDefault(category, List.of());
  }
}
