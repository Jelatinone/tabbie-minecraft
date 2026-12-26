package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.metatabbie.Document;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.metatabbie.Patch;
import cat.tabbie.sdk.registry.Registered;

/**
 * A Java Edition save, registered as {@code minecraft-java:world}. Java's
 * distributions lay out where each one goes, and a family's shapes declared
 * {@code in = World.class}, such as each World's datapacks, are one per World.
 * It is a patch: its parameters are kept on each World, and a server
 * writes those of the World its {@code level-name} names into its
 * {@code server.properties}.
 */
@Registered("minecraft-java:world")
public interface World extends Patch {

  /**
   * How hard the World's mobs are: a parameter users set.
   */
  @Parameter("difficulty")
  interface Difficulty extends Document<Difficulty.Level> {

    /**
     * Returns the difficulty until users set one.
     *
     * @return easy
     */
    @Override
    default Level get() {
      return Level.EASY;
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
  }

  /**
   * The game mode new players start in: a parameter users set.
   */
  @Parameter("gamemode")
  interface GameMode extends Document<GameMode.Mode> {

    /**
     * Returns the game mode until users set one.
     *
     * @return survival
     */
    @Override
    default Mode get() {
      return Mode.SURVIVAL;
    }

    /**
     * The game modes.
     */
    enum Mode {

      SURVIVAL,

      CREATIVE,

      ADVENTURE,

      SPECTATOR
    }
  }
}
