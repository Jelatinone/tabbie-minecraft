package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.registry.Registered;

/**
 * Fabric, a mod loader, registered as {@code minecraft-java:fabric}; never
 * instantiated. Its server is one launcher jar, which starts as every Java
 * server does: on the first start it fetches the game's server jar and the
 * libraries it's missing, named in {@code fabric-server-launcher.properties},
 * into {@code libraries/} and {@code .fabric/}. These are rebuilt, so they
 * aren't kept. Its mods go in {@code mods/}, and their settings in
 * {@code config/}, as on every mod loader.
 */
@Registered("minecraft-java:fabric")
public interface Fabric extends Launcher {
}
