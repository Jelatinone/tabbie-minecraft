package cat.tabbie.minecraft.distribution.bedrock;

import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.metatabbie.Patch;
import cat.tabbie.sdk.registry.Registered;

/**
 * A Bedrock Edition save, registered as {@code minecraft-bedrock:world}.
 * Bedrock's distributions lay out where each one goes. A family adds to each
 * World by extending it, so the shapes in that addition, such as each World's
 * behaviour packs, are one per World. It is a patch: its parameters are kept
 * on each World, and a server writes them once Bedrock's servers start, in
 * phase 7.
 */
@Registered("minecraft-bedrock:world")
public interface World extends Patch {

  /**
   * Returns how hard the World's mobs are.
   *
   * @return the difficulty, easy by default
   */
  @Parameter("difficulty")
  default Difficulty difficulty() {
    return Difficulty.EASY;
  }

  /**
   * Returns the game mode new players start in.
   *
   * @return the game mode, survival by default
   */
  @Parameter("gamemode")
  default GameMode gameMode() {
    return GameMode.SURVIVAL;
  }

  enum Difficulty {

    PEACEFUL,

    EASY,

    NORMAL,

    HARD
  }

  enum GameMode {

    SURVIVAL,

    CREATIVE,

    ADVENTURE
  }
}
