package dev.azariadev.mei;

import dev.azariadev.mei.api.types.TabBarStyle;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.MOD
)
public class Config {
  private static final Builder BUILDER = new Builder();

  private static final BooleanValue USE_ASSET_TABS = BUILDER
    .comment(
      " Determines the source of the tabs in the atlas: ",
        " - true: the atlas tabs will be defined by assets. If the field " +
        "'tabs' is defined, these are the tabs that will be used for the " +
        "atlas. If it isn't, then all tabs defined in assets will be " +
        "available in the atlas.",
        " - false: the atlas will use the tabs from the creative inventory."
    )
    .define("use-asset-tabs", false);

  private static final BooleanValue OVERRIDE_CREATIVE_TABS = BUILDER
    .comment(
      " Replaces the tabs in the creative inventory with the tabs used in " +
        "the item atlas. Groups will be flattened into their member items. " +
        "This setting will be ignored if the source of the atlas's tabs is " +
        "the creative inventory."
    )
    .define("override-creative-tabs", false);

  private static final ConfigValue<List<? extends String>> TABS = BUILDER
    .comment(
      " The list of tabs for this mod, as an array of ids. If this field is " +
        "null or undefined, the mod will automatically build the tab " +
        "collection from all available tabs. This field is ignored if " +
        "'tab-behavior' is set to \"use-creative-tabs\"."
    )
    .defineListAllowEmpty(
      "tabs",
      List.of(),
      Config::validateTabName
    );

  private static final BooleanValue ADD_REST_TAB = BUILDER
    .comment(
      " If true, creates an additional tab containing registered items that " +
        "aren't present in any other tab."
    )
    .define("add-rest-tab", true);

  private static final IntValue ATLAS_COLUMNS = BUILDER
    .comment(" The amount of items to show in each row of the Atlas.")
    .defineInRange("atlas-columns", 8, 0, Integer.MAX_VALUE);

  private static final ConfigValue<String> TAB_BAR_STYLE = BUILDER
    .comment(
      " How the tabs in the tab bar are displayed. Possible values: list, " +
        "cells."
    )
    .defineInList(
      "tab-bar-style",
      "list",
      List.of("list", "cells")
    );

  private static final IntValue TAB_BAR_CELL_COLUMNS = BUILDER
    .comment(" If the tab bar style is 'cells', the amount of columns in the " +
      "tab bar.")
    .defineInRange("tab-bar-cell-columns", 3, 1, Integer.MAX_VALUE);

  private static final BooleanValue DISPLAY_MODS_IN_TOOLTIPS = BUILDER
    .comment(
      " If true, tooltips will display the mod the element belongs to."
    )
    .define("display-mods-in-tooltips", true);


  public static final ForgeConfigSpec SPEC = BUILDER.build();

  private static boolean _useAssetTabs = false;
  private static boolean _overrideCreativeTabs = false;
  private static @Nullable List<ResourceLocation> _tabs = null;
  private static boolean _addRestTab = true;

  private static int _atlasColumns = 9;
  private static TabBarStyle _tabBarStyle = TabBarStyle.LIST;
  private static int _tabBarCellColumns = 3;

  private static boolean _displayModsInTooltips = true;

  public static boolean useAssetTabs () {
    return _useAssetTabs;
  }

  public static boolean overrideCreativeTabs () {
    return _overrideCreativeTabs;
  }

  public static @Nullable List<ResourceLocation> tabs () {
    return _tabs;
  }

  public static boolean addRestTab () {
    return _addRestTab;
  }

  public static int atlasColumns() {
    return _atlasColumns;
  }

  public static TabBarStyle tabBarStyle() {
    return _tabBarStyle;
  }

  public static int tabBarCellColumns () {
    return _tabBarCellColumns;
  }

  public static boolean displayModsInTooltips () {
    return _displayModsInTooltips;
  }

  @SubscribeEvent
  static void onLoad (final ModConfigEvent event) {
    var tabs = TABS.get().stream()
      .flatMap(v -> Optional.ofNullable(ResourceLocation.tryParse(v)).stream())
      .collect(Collectors.toList());

    _useAssetTabs = USE_ASSET_TABS.get();
    _overrideCreativeTabs = OVERRIDE_CREATIVE_TABS.get();
    _tabs = tabs.isEmpty() ? null : tabs;
    _addRestTab = ADD_REST_TAB.get();
    _atlasColumns = ATLAS_COLUMNS.get();
    _tabBarStyle = TabBarStyle.parse(TAB_BAR_STYLE.get());
    _tabBarCellColumns = TAB_BAR_CELL_COLUMNS.get();
    _displayModsInTooltips = DISPLAY_MODS_IN_TOOLTIPS.get();
  }

  private static boolean validateTabName (final Object obj) {
    return obj instanceof String id && ResourceLocation.tryParse(id) != null;
  }
}
