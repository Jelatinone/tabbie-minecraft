package cat.tabbie.minecraft.content;

import cat.tabbie.sdk.content.Artifact;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.moment.Install;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.target.Applies;
import lombok.NonNull;

/**
 * Java loader mod content. Compatibility is declared explicitly per
 * distribution; support for one loader does not imply support for another.
 */
@Registered("minecraft-java:mod")
@Applies(to = "minecraft-java:launcher")
public sealed interface Mod extends Artifact {

  /**
   * Each mod's jar, in {@code mods/} at the root, named as its file, on every
   * Java mod loader.
   */
  @Install
  @Shaped(value = {"mods", "{name}"}, extension = "jar")
  interface Mods extends Shaped.Files.Of<Archive> {
  }

  /**
   * A mod as its provider describes it.
   *
   * @param details the artifact's coordinates, name, source, targets, parity
   *                and relations
   */
  record Default(@NonNull Details details) implements Mod {
  }
}
