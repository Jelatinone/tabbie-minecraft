package cat.tabbie.minecraft.content;

import cat.tabbie.minecraft.distribution.java.World;
import cat.tabbie.sdk.content.Artifact;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Install;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.target.Applies;
import lombok.NonNull;

/**
 * Java world data content, which belongs to a World and is installed in
 * every World. Constructors do not inspect pack metadata or discover world
 * directories.
 */
@Registered("minecraft-java:datapack")
@Applies(to = "minecraft-java:base")
public sealed interface Datapack extends Artifact {

  /**
   * Each World, with its datapacks.
   */
  interface PlacedAtEachWorld extends World {

    /**
     * Each datapack in a World's {@code datapacks/}, as the zip it is, named
     * as its file, on every Java distribution. It is laid out inside each
     * World, so every World gets it. The game loads a zipped datapack as it
     * is, and unpacking one wrapped in a folder of its own would bury its
     * {@code pack.mcmeta} too deep to load.
     */
    @Install
    @Shaped({"datapacks", "{name}"})
    interface Datapacks extends Shaped.Files.Of<Archive> {
    }
  }

  /**
   * A datapack as its provider describes it.
   *
   * @param details the artifact's coordinates, name, source, targets, parity
   *                and relations
   */
  record Default(@NonNull Details details) implements Datapack {
  }
}
