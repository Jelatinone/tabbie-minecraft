package cat.tabbie.minecraft.distribution.bedrock;

import cat.tabbie.sdk.meta.attribute.Applies;
import cat.tabbie.sdk.meta.registry.Registered;
import cat.tabbie.sdk.target.Environment;

/**
 * Server-only Bedrock runtimes that load plugins, registered as
 * {@code minecraft-bedrock:manager}: every plugin server extends it, so a
 * declaration naming it names all of them. Which of them also load behaviour
 * and resource packs, and how, the pack families' installs declare.
 */
@Registered("minecraft-bedrock:manager")
@Applies(environments = Environment.SERVER)
public interface Manager extends Bedrock {
}
