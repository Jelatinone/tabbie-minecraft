package cat.tabbie.minecraft.content;

import cat.tabbie.minecraft.distribution.bedrock.World;
import cat.tabbie.sdk.content.Artifact;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Install;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.target.Applies;
import lombok.NonNull;

/**
 * Bedrock behaviour content, which changes how a game plays. Each
 * distribution loads packs in its own way, so a pack installs in one of two,
 * a group each:
 * <ul>
 * <li>vanilla Bedrock and Endstone load a behaviour pack from a World, so the
 * pack is unpacked into every World ({@link UnpackedIntoEachWorld});</li>
 * <li>Nukkit-MOT loads every behaviour pack it holds for the whole Cat, from
 * one folder at its root, so the pack is unpacked there alone, once its
 * manifest is found to write its version as numbers
 * ({@link UnpackedAtRoot}).</li>
 * </ul>
 * The other Bedrock servers load none, so no install applies to them. Vanilla
 * Bedrock and Endstone load a World's pack only once its pack list names it;
 * that list is kept consistent with the packs present by its own form, not by
 * the install.
 */
@Registered("minecraft-bedrock:behaviourpack")
public sealed interface Behaviourpack extends Artifact {

  /**
   * Each World, with packs unpacked into it, on vanilla Bedrock and Endstone.
   */
  @Applies(to = {"minecraft-bedrock:vanilla", "minecraft-bedrock:endstone"})
  interface UnpackedIntoEachWorld extends World {

    /**
     * Each pack unpacked into a folder of its own in a World's
     * {@code behavior_packs/}, named as its file. It is laid out inside each
     * World, so every World gets it.
     */
    @Install
    @Shaped({"behavior_packs", "{name}"})
    interface Packs extends Shaped.Folders.Of<Manifest> {
    }
  }

  /**
   * Packs unpacked for the whole Cat, on Nukkit-MOT.
   */
  @Applies(to = "minecraft-bedrock:nukkit-mot")
  interface UnpackedAtRoot {

    /**
     * Each pack unpacked into a folder of its own in {@code behaviour_packs/}
     * at the root, named as its file.
     */
    @Install
    @Shaped({"behaviour_packs", "{name}"})
    interface Packs extends Shaped.Folders.Of<Manifest.Numbered> {
    }
  }

  /**
   * A behaviour pack as its provider describes it.
   *
   * @param details the artifact's coordinates, name, source, targets, parity
   *                and relations
   */
  record Default(@NonNull Details details) implements Behaviourpack {
  }
}
