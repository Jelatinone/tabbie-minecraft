package cat.tabbie.minecraft.distribution.bedrock;

import cat.tabbie.sdk.metatabbie.Collar;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.registry.Registered;

/**
 * A Bedrock Edition save, registered as {@code minecraft-bedrock:world}.
 * Bedrock's distributions lay out where each one goes, and a family's shapes
 * declared {@code in = World.class}, such as each World's behaviour packs, are
 * one per World. Its parameters are kept on each Collar; a server writes them
 * once Bedrock's servers start, in phase 7.
 */
@Registered("minecraft-bedrock:world")
public interface World extends Collar {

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
