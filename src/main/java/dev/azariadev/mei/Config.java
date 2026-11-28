package dev.azariadev.mei;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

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
      " Determines the source of the tabs in the atlas: " +
        " - true: the atlas tabs will be defined by assets. If the field " +
        "'tabs' is defined, these are the tabs that will be used for the " +
        "atlas. If it isn't, then all tabs defined in assets will be " +
        "available in the atlas." +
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
    .defineInRange("atlas-columns", 12, 0, Integer.MAX_VALUE);

  public static final ForgeConfigSpec SPEC = BUILDER.build();

  private static boolean _useAssetTabs;
  private static boolean _overrideCreativeTabs;
  private static Optional<List<ResourceLocation>> _tabs;
  private static boolean _addRestTab;
  private static int _atlasColumns;

  public static boolean useAssetTabs () {
    return _useAssetTabs;
  }

  public static boolean overrideCreativeTabs () {
    return _overrideCreativeTabs;
  }

  public static Optional<List<ResourceLocation>> tabs () {
    return _tabs;
  }

  public static boolean addRestTab () {
    return _addRestTab;
  }

  public static int atlasColumns() { return _atlasColumns; }

  @SubscribeEvent
  static void onLoad (final ModConfigEvent event) {
    var tabs = TABS.get().stream()
      .map(str -> ResourceLocation.tryParse(str))
      .filter(id -> id != null)
      .collect(Collectors.toList());

    _useAssetTabs = USE_ASSET_TABS.get();
    _overrideCreativeTabs = OVERRIDE_CREATIVE_TABS.get();
    _tabs = tabs.isEmpty() ? Optional.empty() : Optional.of(tabs);
    _addRestTab = ADD_REST_TAB.get();
    _atlasColumns = ATLAS_COLUMNS.get();
  }

  private static boolean validateTabName (final Object obj) {
    return obj instanceof String id && ResourceLocation.tryParse(id) != null;
  }
}
