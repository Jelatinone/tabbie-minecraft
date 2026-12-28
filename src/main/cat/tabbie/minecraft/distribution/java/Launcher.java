package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;

/**
 * Java loaders supporting mods on clients and dedicated servers, registered
 * as {@code minecraft-java:launcher}: every loader extends it, so a declaration
 * naming it names all of them.
 */
@Registered("minecraft-java:launcher")
public interface Launcher extends Java {

  /**
   * The mods' settings, in {@code config/}, where every Java mod loader has
   * its mods keep them, on servers and clients alike. They're the mods'
   * settings, not the lock's, so they're kept with the Coat.
   */
  @Shaped("config")
  @Tracked
  interface ModSettings extends Shaped.Folder {
  }
}
