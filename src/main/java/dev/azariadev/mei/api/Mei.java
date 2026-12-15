package dev.azariadev.mei.api;

import dev.azariadev.mei.registry.MeiRegistryImpl;

/**
 * The central container for Mei resources.
 */
public /*static*/ final class Mei {
  private Mei () {}

  private static MeiRegistry _registry = new MeiRegistryImpl();

  public static MeiRegistry registry () {
    return _registry;
  }

  public static void updateRegistry (MeiRegistry provider) {
    _registry = provider;
  }
}
