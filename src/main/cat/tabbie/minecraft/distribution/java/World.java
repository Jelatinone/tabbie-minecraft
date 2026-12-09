package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.util.Locale;

import cat.tabbie.sdk.dialogue.Dialogue;
import cat.tabbie.sdk.metatabbie.Coat;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.moment.Change;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import lombok.NonNull;

/**
 * A Java Edition save, registered as {@code minecraft-java:world}. Java's
 * distributions lay out where each one goes, and a family's shapes declared
 * {@code in = World.class}, such as each World's datapacks, are one per World.
 * It is a Coat kind: its parameters are kept on each World, and a server
 * writes those of the World its {@code level-name} names into its
 * {@code server.properties}.
 */
@Registered("minecraft-java:world")
public interface World extends Coat {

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

  /**
   * Types a new difficulty into a running server.
   *
   * @param change the difficulty before and after
   * @throws IOException when the line can't be typed
   */
  @Parameter("difficulty")
  @Change.After
  @Applies(environments = Environment.SERVER)
  default void typeDifficulty(@NonNull Change<Difficulty> change) throws IOException {
    Dialogue.input(String.format("difficulty %s", change.after().name().toLowerCase(Locale.ROOT))).send();
  }

  /**
   * Types a new game mode for new players into a running server.
   *
   * @param change the game mode before and after
   * @throws IOException when the line can't be typed
   */
  @Parameter("gamemode")
  @Change.After
  @Applies(environments = Environment.SERVER)
  default void typeGameMode(@NonNull Change<GameMode> change) throws IOException {
    Dialogue.input(String.format("defaultgamemode %s", change.after().name().toLowerCase(Locale.ROOT))).send();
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

    ADVENTURE,

    SPECTATOR
  }
}
