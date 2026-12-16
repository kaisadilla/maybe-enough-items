package dev.azariadev.mei.api;

import dev.azariadev.mei.mei.registry.MeiRegistryImpl;

/**
 * The central namespace for MEI's publicly available data.
 */
public /*static*/ final class Mei {
  private Mei () {}

  private static MeiRegistry _registry = new MeiRegistryImpl();

  public static MeiRegistry registry () {
    return _registry;
  }

  /**
   * Replaces the current MEI registry with the one provided. This method is
   * designed to be used by MeiReloadManager. No one else is expected to use it.
   */
  public static void updateRegistry (MeiRegistry registry) {
    _registry = registry;
  }
}
