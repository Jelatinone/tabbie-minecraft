package cat.tabbie.minecraft.content;

import cat.tabbie.sdk.content.Artifact;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.moment.Install;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;
import lombok.NonNull;

/**
 * Plugin-server content. Compatibility is declared explicitly per
 * distribution; support for one server fork does not imply support for
 * another.
 */
@Registered("minecraft:plugin")
@Applies(to = {"minecraft-java:manager", "minecraft-bedrock:manager"})
public sealed interface Plugin extends Artifact {

  /**
   * The plugins folder at the root, on every Java or Bedrock plugin server.
   * Plugins write their settings beside their jars, so it is kept with the
   * Coat.
   */
  @Shaped("plugins")
  @Tracked
  interface Plugins extends Shaped.Folder {

    /**
     * Each plugin's jar, named as its file. The jars come from the lock, not
     * the Coat.
     */
    @Install
    @Shaped(value = "{name}", extension = "jar")
    interface Jars extends Shaped.Files.Of<Archive> {
    }
  }

  /**
   * A plugin as its provider describes it.
   *
   * @param details the artifact's coordinates, name, source, targets, parity
   *                and relations
   */
  record Default(@NonNull Details details) implements Plugin {
  }
}
