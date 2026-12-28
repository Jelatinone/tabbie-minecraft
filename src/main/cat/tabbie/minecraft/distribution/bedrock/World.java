package cat.tabbie.minecraft.distribution.bedrock;

import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.metatabbie.Patch;
import cat.tabbie.sdk.registry.Registered;

/**
 * A Bedrock Edition save, registered as {@code minecraft-bedrock:world}.
 * Bedrock's distributions lay out where each one goes. A family adds to each
 * World by extending it, so the shapes in that addition, such as each World's
 * behaviour packs, are one per World. It is a patch: its parameters are kept
 * on each World, and a server writes those of the World its
 * {@code level-name} names into its {@code server.properties}. They only hold
 * a value, acting on no change, so they are methods, not documents.
 */
@Registered("minecraft-bedrock:world")
public interface World extends Patch {

  /**
   * Returns how hard the World's mobs are.
   *
   * @return the difficulty, easy by default
   */
  @Parameter("difficulty")
  default Level difficulty() {
    return Level.EASY;
  }

  /**
   * Returns the game mode new players start in.
   *
   * @return the game mode, survival by default
   */
  @Parameter("gamemode")
  default Mode gameMode() {
    return Mode.SURVIVAL;
  }

  /**
   * The difficulties.
   */
  enum Level {

    PEACEFUL,

    EASY,

    NORMAL,

    HARD
  }

  /**
   * The game modes.
   */
  enum Mode {

    SURVIVAL,

    CREATIVE,

    ADVENTURE
  }
}
