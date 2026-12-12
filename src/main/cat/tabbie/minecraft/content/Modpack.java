package cat.tabbie.minecraft.content;

import cat.tabbie.sdk.content.Artifact;
import cat.tabbie.sdk.moment.Install;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.target.Applies;
import lombok.NonNull;

/**
 * Self-contained pack content owned by one artifact, including every extracted
 * file. Embedded mods are not separate artifacts or external dependencies. A
 * modpack unpacks over the root of the Cat, on vanilla Java, any Java mod
 * loader, and every Bedrock distribution: {@code @Install} on the family
 * itself, the Cat's root.
 *
 * Client and server variants are published as separate target-specific builds,
 * because every artifact of a build installs on every target it advertises.
 * Manifest formats that download their contents, such as Modrinth's or
 * CurseForge's, need an importer rather than this artifact.
 */
@Registered("minecraft:modpack")
@Install
@Applies(to = {"minecraft-java:vanilla", "minecraft-java:launcher", "minecraft-bedrock:base"})
public sealed interface Modpack extends Artifact {

  /**
   * A modpack as its provider describes it.
   *
   * @param details the artifact's coordinates, name, source, targets, parity
   *                and relations
   */
  record Default(@NonNull Details details) implements Modpack {
  }
}
