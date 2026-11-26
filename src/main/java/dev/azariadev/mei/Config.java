package dev.azariadev.mei;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.Builder;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.List;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(
  modid = Main.MOD_ID,
  bus = Mod.EventBusSubscriber.Bus.MOD
)
public class Config {
  private static final List<String> TAB_BEHAVIORS = List.of(
    "use-creative-tabs",
    "use-custom-tabs",
    "replace-creative-tabs"
  );

  private static final Builder BUILDER = new Builder();

  private static final ConfigValue<String> TAB_BEHAVIOR =
    BUILDER
      .comment(
        " Determines the way tabs are built in the atlas and in the creative" +
          "inventory.",
        " Allowed values:",
        " \"use-creative-tabs\": the Atlas will use the creative inventory's" +
          "tabs.",
        " \"use-custom-tabs\": the Atlas will use its own tabs. By default, " +
          "the atlas will build its tab collection from all tabs available " +
          "from data packs (files located at " +
          "{namespace}/item_atlas/tabs/{name}.json). To define a custom tab " +
          "collection, define the field 'tabs' as an array of tab ids.",
        " \"replace-creative-tabs\": same behavior as \"use-custom-tabs\", " +
          "but it also replaces the tabs in the creative inventory with the " +
          "tabs in the Atlas."
      )
      .defineInList("tab-behavior", "use-creative-tabs", TAB_BEHAVIORS);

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

  static final ForgeConfigSpec SPEC = BUILDER.build();

  private static String _tabBehavior;
  private static List<ResourceLocation> _tabs;
  private static boolean _addRestTab;

  private static boolean validateTabName (final Object obj) {
    return obj instanceof String id && ResourceLocation.tryParse(id) != null;
  }

  @SubscribeEvent
  static void onLoad (final ModConfigEvent event) {
    _tabBehavior = TAB_BEHAVIOR.get();
    _tabs = TABS.get().stream()
      .map(str -> ResourceLocation.tryParse(str))
      .filter(id -> id != null)
      .collect(Collectors.toList());
    _addRestTab = ADD_REST_TAB.get();
  }
}
