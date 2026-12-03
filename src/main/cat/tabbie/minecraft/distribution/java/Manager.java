package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.meta.attribute.Applies;
import cat.tabbie.sdk.meta.registry.Registered;
import cat.tabbie.sdk.target.Environment;

/**
 * Server-only Java runtimes that load plugins, registered as
 * {@code minecraft-java:manager}: every plugin server extends it, so a
 * declaration naming it names all of them.
 */
@Registered("minecraft-java:manager")
@Applies(environments = Environment.SERVER)
public interface Manager extends Java {
}
