package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.util.Locale;

import cat.tabbie.sdk.dialogue.Dialogue;
import cat.tabbie.sdk.metatabbie.Document;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.metatabbie.Patch;
import cat.tabbie.sdk.moment.Change;
import cat.tabbie.sdk.moment.Moment;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import lombok.NonNull;

/**
 * A Java Edition save, registered as {@code minecraft-java:world}. Java's
 * distributions lay out where each one goes. A family adds to each World by
 * extending it, so the shapes in that addition, such as each World's
 * datapacks, are one per World. It is a patch: its parameters are kept on
 * each World, and a server writes those of the World its {@code level-name}
 * names into its {@code server.properties}.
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

  /**
   * The moments typing a World's settings into the server running it, as
   * they change.
   */
  @Applies(environments = Environment.SERVER)
  interface Server {

    /**
     * Types a new difficulty into a running server.
     */
    interface DifficultyOnChange extends Difficulty, Moment<Change<Difficulty.Level>> {

      /**
       * Types the new difficulty.
       *
       * @param change the difficulty before and after
       * @throws IOException when the line can't be typed
       */
      @Override
      default void after(@NonNull Change<Difficulty.Level> change) throws IOException {
        Dialogue.input(String.format("difficulty %s", change.after().name().toLowerCase(Locale.ROOT))).send();
      }
    }

    /**
     * Types a new game mode for new players into a running server.
     */
    interface GameModeOnChange extends GameMode, Moment<Change<GameMode.Mode>> {

      /**
       * Types the new game mode.
       *
       * @param change the game mode before and after
       * @throws IOException when the line can't be typed
       */
      @Override
      default void after(@NonNull Change<GameMode.Mode> change) throws IOException {
        Dialogue.input(String.format("defaultgamemode %s", change.after().name().toLowerCase(Locale.ROOT))).send();
      }
    }
  }
}
