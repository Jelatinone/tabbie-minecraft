package cat.tabbie.minecraft.content;

import static cat.tabbie.sdk.target.Environment.CLIENT;

import cat.tabbie.sdk.content.Artifact;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Install;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.target.Applies;
import lombok.NonNull;

/**
 * Resource content, which changes how a game looks and sounds. Each edition
 * places and loads its packs in its own way, so Java and Bedrock packs are
 * separate families. An install makes a pack available to the client; turning
 * it on for a whole client is left to the player using it.
 */
public sealed interface Resourcepack extends Artifact {

  /**
   * Java resource content, installed as one file where a client accepts it.
   * Servers deliver resource packs themselves, so it installs on clients
   * alone.
   */
  @Registered("minecraft-java:resourcepack")
  @Applies(to = "minecraft-java:base", environments = CLIENT)
  sealed interface Java extends Resourcepack {

    /**
     * Each pack in {@code resourcepacks/} at the root, as the zip it is, named
     * as its file, on every Java client.
     */
    @Install
    @Shaped({"resourcepacks", "{name}"})
    interface Packs extends Shaped.Files.Of<Archive> {
    }

    /**
     * A Java resource pack as its provider describes it.
     *
     * @param details the artifact's coordinates, name, source, targets, parity
     *                and relations
     */
    record Default(@NonNull Details details) implements Java {
    }
  }

  /**
   * Bedrock resource content. Its files are available to the whole Cat, in
   * {@code resource_packs/} at the root. Each distribution loads packs in its
   * own way, so a pack installs in one of three, a group each:
   * <ul>
   * <li>vanilla Bedrock and Endstone load a pack from a folder, so the pack is
   * unpacked ({@link UnpackedWithAnyVersion});</li>
   * <li>Nukkit-MOT and Cloudburst Server load a pack from a folder too, but
   * read only a version written as numbers
   * ({@link UnpackedWithNumberedVersion});</li>
   * <li>Cloudburst Nukkit and PowerNukkitX load only archives, so the pack is
   * placed as the archive it is ({@link ArchivedWithNumberedVersion}).</li>
   * </ul>
   * Each install shape reads the pack in the form those servers read, so a
   * pack one of them could not load, such as one whose {@link Manifest
   * manifest} writes its version as a string, is refused before anything is
   * placed. Vanilla Bedrock and Endstone send a World only the packs its pack
   * list names; that list is kept consistent with the packs present by its
   * own form, not by the install.
   */
  @Registered("minecraft-bedrock:resourcepack")
  sealed interface Bedrock extends Resourcepack {

    /**
     * Unpacked packs, whose version may be three numbers or a string, on
     * vanilla Bedrock and Endstone.
     */
    @Applies(to = {"minecraft-bedrock:vanilla", "minecraft-bedrock:endstone"})
    interface UnpackedWithAnyVersion {

      /**
       * Each pack unpacked into a folder of its own, named as its file. Only
       * the folder holding its manifest is unpacked, so a pack wrapped in a
       * folder of its own unpacks as if it were not.
       */
      @Install
      @Shaped({"resource_packs", "{name}"})
      interface Packs extends Shaped.Folders.Of<Manifest> {
      }
    }

    /**
     * Unpacked packs whose version is written as numbers, on Nukkit-MOT and
     * Cloudburst Server.
     */
    @Applies(to = {"minecraft-bedrock:cloudburst", "minecraft-bedrock:nukkit-mot"})
    interface UnpackedWithNumberedVersion {

      /**
       * Each pack unpacked into a folder of its own, named as its file.
       */
      @Install
      @Shaped({"resource_packs", "{name}"})
      interface Packs extends Shaped.Folders.Of<Manifest.Numbered> {
      }
    }

    /**
     * Archived packs, on Cloudburst Nukkit and PowerNukkitX, which read the
     * manifest only at the archive's root or one folder down, and only a
     * version written as numbers.
     */
    @Applies(to = {"minecraft-bedrock:cloudburst-nukkit", "minecraft-bedrock:power-nukkit"})
    interface ArchivedWithNumberedVersion {

      /**
       * Each pack as the archive it is, named as its file.
       */
      @Install
      @Shaped({"resource_packs", "{name}"})
      interface Packs extends Shaped.Files.Of<Manifest.Archived> {
      }
    }

    /**
     * A Bedrock resource pack as its provider describes it.
     *
     * @param details the artifact's coordinates, name, source, targets, parity
     *                and relations
     */
    record Default(@NonNull Details details) implements Bedrock {
    }
  }
}
