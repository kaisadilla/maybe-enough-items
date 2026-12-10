package dev.azariadev.mei.api;

import dev.azariadev.mei.registry.MeiRegistryImpl;

/**
 * The central container for Mei resources.
 */
public /*static*/ final class Mei {
  private Mei () {}

  private static MeiProvider _provider = new MeiRegistryImpl();

  public static MeiProvider provider () {
    return _provider;
  }

  public static void updateProvider (MeiProvider provider) {
    _provider = provider;
  }
}
