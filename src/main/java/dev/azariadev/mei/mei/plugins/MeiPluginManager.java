package dev.azariadev.mei.mei.plugins;

import dev.azariadev.mei.api.plugins.MeiPlugin;

import java.util.ArrayList;
import java.util.List;

public /*static*/ final class MeiPluginManager {
  private MeiPluginManager () {}

  private static final List<MeiPlugin> _plugins = new ArrayList<>();

  public static void registerPlugin (MeiPlugin plugin) {
    _plugins.add(plugin);
  }

  public static List<MeiPlugin> getPlugins () {
    return List.copyOf(_plugins);
  }
}
