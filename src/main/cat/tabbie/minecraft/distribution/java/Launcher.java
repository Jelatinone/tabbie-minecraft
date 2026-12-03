package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.meta.registry.Registered;

/**
 * Java loaders supporting mods on clients and dedicated servers, registered
 * as {@code minecraft-java:launcher}: every loader extends it, so a declaration
 * naming it names all of them.
 */
@Registered("minecraft-java:launcher")
public interface Launcher extends Java {
}
