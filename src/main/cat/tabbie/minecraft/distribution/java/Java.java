package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.dialogue.Dialogue;
import cat.tabbie.sdk.distribution.Distribution;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.form.Json;
import cat.tabbie.sdk.form.Properties;
import cat.tabbie.sdk.metatabbie.Agreement;
import cat.tabbie.sdk.metatabbie.Document;
import cat.tabbie.sdk.metatabbie.Home;
import cat.tabbie.sdk.metatabbie.Inline;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.modifier.Min;
import cat.tabbie.sdk.moment.At;
import cat.tabbie.sdk.moment.Change;
import cat.tabbie.sdk.moment.Command;
import cat.tabbie.sdk.moment.Help;
import cat.tabbie.sdk.moment.Hold;
import cat.tabbie.sdk.moment.Moment;
import cat.tabbie.sdk.moment.Resume;
import cat.tabbie.sdk.moment.Start;
import cat.tabbie.sdk.moment.Stop;
import cat.tabbie.sdk.platform.Bytes;
import cat.tabbie.sdk.platform.Execution;
import cat.tabbie.sdk.platform.Port;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.rule.Require;
import cat.tabbie.sdk.shape.Install;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.tree.State;
import lombok.NonNull;

/**
 * The base of every Java Edition distribution, registered as
 * {@code minecraft-java:base}, so a declaration naming it names all of them.
 * Every Java distribution reads its versions as a {@link JavaVersion}: Mojang's
 * releases and snapshots. Its shapes lay out what every Java distribution keeps
 * in the same place: its build, its server's settings and its Worlds, of which
 * a server runs the one its {@code level-name} names. A server starts its jar
 * with Java, stops and holds its saving through its console, asks once for
 * Minecraft's EULA, and keeps its operators.
 */
@Catalog(JavaVersion.class)
@Registered("minecraft-java:base")
public interface Java extends Distribution {

  /**
   * Returns the memory a server's Java may use as its heap. The Cat's own
   * memory limit, if it has one, is Tabbie's and leaves room for the rest of
   * the JVM.
   *
   * @return the memory, 2 gigabytes by default
   */
  @Parameter
  default Bytes memory() {
    return Bytes.of(2, Bytes.Unit.GIGABYTES);
  }

  /**
   * What only a server has, and how it runs: its jar, started with Java, and
   * its console; its settings, EULA, operators' file, whitelist and ban lists;
   * its Worlds; and the moments typing its operators and whitelist in.
   */
  @Applies(environments = Environment.SERVER)
  interface Server {

    /**
     * Starts the server's jar with Java and as much heap as its memory says,
     * up once it says it's done.
     */
    interface ServerOnStart extends Java, At<Start> {

      /**
       * Returns the server's jar.
       *
       * @return the jar
       */
      @Require(ServerExecutable.class)
      ServerExecutable server();

      /**
       * Says core runs the jar. A loader whose server isn't that jar redefines
       * it, and may need to read what its installer left to say what runs.
       *
       * @param start the start
       * @return a start running the jar
       * @throws IOException when what runs can't be told, as a redefinition's
       *                     may not be
       */
      @Override
      default Start at(@NonNull Start start) throws IOException {
        return new Start.Running.Managed(Execution.of(
            "java",
            "-Xmx%dM".formatted(memory().in(Bytes.Unit.MEGABYTES)),
            "-jar",
            server().node().name(),
            "nogui"),
            "Done \\(");
      }
    }

    /**
     * Asks the server to stop, saving its Worlds.
     */
    interface ServerOnStop extends Java, At<Stop> {

      /**
       * Types {@code stop}.
       *
       * @param stop the stop
       * @return the stop
       * @throws IOException when the line can't be typed
       */
      @Override
      default Stop at(@NonNull Stop stop) throws IOException {
        Dialogue.input("stop").send();
        return stop;
      }
    }

    /**
     * Turns saving off and saves everything, once the server says it has, so
     * every file is safe to copy.
     */
    interface ServerOnHold extends Java, At<Hold> {

      /**
       * Types {@code save-off} and {@code save-all flush}, and waits for the
       * save.
       *
       * @param hold the hold
       * @return a hold holding every file until the server resumes
       * @throws IOException when a line can't be typed, or the save isn't
       *                     heard in time
       */
      @Override
      default Hold at(@NonNull Hold hold) throws IOException {
        Dialogue.input("save-off").send();
        Dialogue.input("save-all flush").send();
        Dialogue.await("Saved the game", Duration.ofMinutes(1)).send();
        return new Hold.Held.Everything();
      }
    }

    /**
     * Turns saving back on after a hold.
     */
    interface ServerOnResume extends Java, At<Resume> {

      /**
       * Types {@code save-on}.
       *
       * @param resume the resume
       * @return the resume
       * @throws IOException when the line can't be typed
       */
      @Override
      default Resume at(@NonNull Resume resume) throws IOException {
        Dialogue.input("save-on").send();
        return resume;
      }
    }

    /**
     * A server's build: the jar at its root, named as the release's file.
     */
    @Install
    @Shaped(value = "{name}", extension = "jar")
    interface ServerExecutable extends Shaped.File.Of<Archive> {
    }

    /**
     * A server's settings, {@code server.properties}, kept with the Coat. The
     * server's own settings are its parameters, kept key by key, and every
     * other key stays as the file has it. Each save's settings, such as its
     * difficulty, are its World's: {@code level-name} names the World, and
     * writes its settings here beside it, as {@link Inline @Inline} says.
     */
    @Shaped("server")
    @Tracked
    interface ServerProperties extends Shaped.File.Of<Properties> {

      /**
       * Returns the port the server listens on, claimed on the machine before
       * each start.
       *
       * @return the port, 25565 over TCP by default
       */
      @Parameter("server-port")
      default Port port() {
        return new Port(25565, Port.Protocol.TCP);
      }

      /**
       * Returns the message shown in the server list.
       *
       * @return the message, "A Minecraft Server" by default
       */
      @Parameter("motd")
      default String motd() {
        return "A Minecraft Server";
      }

      /**
       * Returns how many players may be on at once.
       *
       * @return the most players, 20 by default
       */
      @Parameter("max-players")
      @Min(0)
      default int maxPlayers() {
        return 20;
      }

      /**
       * Returns whether players are checked with Mojang's accounts.
       *
       * @return true, by default
       */
      @Parameter("online-mode")
      default boolean onlineMode() {
        return true;
      }

      /**
       * Returns whether only the players on the whitelist may join.
       *
       * @return whether the whitelist is on, off by default
       */
      @Parameter("white-list")
      default boolean whitelist() {
        return false;
      }

      /**
       * Returns whether players taken off the whitelist while they play are
       * kicked, rather than only kept out once they leave.
       *
       * @return whether the whitelist is enforced, not by default
       */
      @Parameter("enforce-whitelist")
      default boolean enforceWhitelist() {
        return false;
      }

      /**
       * Returns the World the server runs: one the Cat holds, written as its
       * name, with its own settings beside it. The player picks it, so it has
       * no default.
       *
       * @return the World
       */
      @Parameter("level-name")
      @Inline
      World level();

    }

    /**
     * A server's {@code eula.txt}.
     */
    @Shaped(value = "eula", extension = "txt")
    interface Eula extends Shaped.File.Of<Properties> {

      /**
       * Writes whether the EULA is accepted before each start, after the
       * acceptance is asked for, and checks the server read it once it's up.
       */
      interface EulaOnStart extends Eula, Moment<Start> {

        /**
         * Returns when the EULA was accepted on this machine.
         *
         * @return the time, or empty until it is
         */
        @Require(EulaAccepted.class)
        Optional<Instant> accepted();

        /**
         * Writes whether the EULA is accepted.
         *
         * @param start the start
         * @throws IOException when the file can't be written
         */
        @Override
        default void before(@NonNull Start start) throws IOException {
          write(form().with(Map.of("eula", accepted().isPresent())));
        }

        /**
         * Checks the server started with {@code eula.txt} saying the EULA is
         * accepted.
         *
         * @param start the start
         * @throws IOException when the file can't be read, or doesn't say so
         */
        @Override
        default void after(@NonNull Start start) throws IOException {
          if (!form().value("eula", boolean.class).orElse(false)) {
            throw new IOException("The server started without eula.txt saying the EULA is accepted.");
          }
        }
      }
    }

    /**
     * A server's {@code ops.json}, where the game keeps its operators.
     */
    @Shaped("ops")
    interface Ops extends Shaped.File.Of<Json> {

      /**
       * Returns the players the file lists.
       *
       * @return their names, none when the file doesn't exist yet
       * @throws IOException when the file can't be read
       */
      default Set<String> held() throws IOException {
        return node().state() instanceof State.File
            ? Stream.of(form().tree())
                .flatMap(tree -> tree.isArray() ? tree.values().stream() : Stream.empty())
                .map(entry -> entry.path("name").asString(""))
                .filter(player -> !player.isEmpty())
                .collect(Collectors.toSet())
            : Set.of();
      }
    }

    /**
     * Types a change of the operators into a running server.
     */
    interface OperatorsOnChange extends Operators, Moment<Change<List<String>>> {

      /**
       * Types the change.
       *
       * @param change the operators before and after
       * @throws IOException when a line can't be typed
       */
      @Override
      default void after(@NonNull Change<List<String>> change) throws IOException {
        retype(change.after(), change.before());
      }
    }

    /**
     * Makes a server's operators the listed ones, once it's up: those listed
     * whom {@code ops.json} doesn't hold are made operators, and those it holds
     * who aren't listed are no longer.
     */
    interface OperatorsOnStart extends Operators, Moment<Start> {

      /**
       * Returns the server's {@code ops.json}.
       *
       * @return the file
       */
      @Require(Ops.class)
      Ops ops();

      /**
       * Types the operators in, once the server is up.
       *
       * @param start the start
       * @throws IOException when {@code ops.json} can't be read, or a line
       *                     can't be typed
       */
      @Override
      default void after(@NonNull Start start) throws IOException {
        retype(get(), ops().held());
      }
    }

    /**
     * A server's {@code whitelist.json}, where the game keeps the players it
     * lets join while its whitelist is on. The game rewrites it whenever the
     * whitelist changes, in the game too, so it's read rather than kept.
     */
    @Shaped("whitelist")
    interface Whitelist extends Shaped.File.Of<Json> {

      /**
       * Returns the players the file lists.
       *
       * @return their names, none when the file doesn't exist yet
       * @throws IOException when the file can't be read
       */
      default Set<String> held() throws IOException {
        return node().state() instanceof State.File
            ? Stream.of(form().tree())
                .flatMap(tree -> tree.isArray() ? tree.values().stream() : Stream.empty())
                .map(entry -> entry.path("name").asString(""))
                .filter(player -> !player.isEmpty())
                .collect(Collectors.toSet())
            : Set.of();
      }
    }

    /**
     * Types a change of the whitelist into a running server.
     */
    interface WhitelistedOnChange extends Whitelisted, Moment<Change<List<String>>> {

      /**
       * Types the change.
       *
       * @param change the whitelist before and after
       * @throws IOException when a line can't be typed
       */
      @Override
      default void after(@NonNull Change<List<String>> change) throws IOException {
        retype(change.after(), change.before());
      }
    }

    /**
     * Makes a server's whitelist the listed players, once it's up: those
     * listed whom {@code whitelist.json} doesn't hold are added, and those it
     * holds who aren't listed are removed.
     */
    interface WhitelistedOnStart extends Whitelisted, Moment<Start> {

      /**
       * Returns the server's {@code whitelist.json}.
       *
       * @return the file
       */
      @Require(Whitelist.class)
      Whitelist whitelist();

      /**
       * Types the whitelist in, once the server is up.
       *
       * @param start the start
       * @throws IOException when {@code whitelist.json} can't be read, or a
       *                     line can't be typed
       */
      @Override
      default void after(@NonNull Start start) throws IOException {
        retype(get(), whitelist().held());
      }
    }

    /**
     * A server's {@code banned-players.json}: the players it keeps out, with
     * why and until when. Bans are made in the game, so the file is what's
     * true, and it's kept whole with the Coat.
     */
    @Shaped("banned-players")
    @Tracked
    interface BannedPlayers extends Shaped.File.Of<Json> {
    }

    /**
     * A server's {@code banned-ips.json}: the addresses it keeps out, with why
     * and until when, kept whole with the Coat as the players' bans are.
     */
    @Shaped("banned-ips")
    @Tracked
    interface BannedIps extends Shaped.File.Of<Json> {
    }

    /**
     * A server's Worlds: each a folder at its root, named by its World. The
     * server runs the one its {@code level-name} names.
     */
    @Shaped("{name}")
    interface Levels extends Shaped.Folders.Of<World> {
    }
  }

  /**
   * A client's build: the jar in {@code versions/}, named as the release's
   * file.
   */
  @Install
  @Shaped(value = {"versions", "{name}"}, extension = "jar")
  @Applies(environments = Environment.CLIENT)
  interface ClientExecutable extends Shaped.File.Of<Archive> {
  }

  /**
   * When Minecraft's EULA was accepted on this machine, if it was; kept in
   * Home, so it is asked for once for every server, before its first start.
   */
  @Home
  interface EulaAccepted extends Agreement {

    /**
     * Returns the question users answer.
     *
     * @return the question, with the EULA's address
     */
    @Override
    default String question() {
      return "Do you accept Minecraft's EULA (https://aka.ms/MinecraftEULA)?";
    }
  }

  /**
   * The players who may use every command on a server, by name, in the order
   * they were made: a parameter users set, with the commands
   * {@code minecraft-java:op} and {@code minecraft-java:deop}.
   */
  @Parameter("operators")
  interface Operators extends Document<List<String>> {

    /**
     * Returns the operators until users set some.
     *
     * @return none
     */
    @Override
    default List<String> get() {
      return List.of();
    }

    /**
     * Types {@code op} for each operator not held, then {@code deop} for each
     * held player who isn't an operator.
     *
     * @param operators the players who are to be operators
     * @param held      the players who are operators now
     * @throws IOException when a line can't be typed
     */
    default void retype(@NonNull List<String> operators, @NonNull Collection<String> held) throws IOException {
      for (String player : operators) {
        if (!held.contains(player)) {
          Dialogue.input(String.format("op %s", player)).send();
        }
      }
      for (String player : held) {
        if (!operators.contains(player)) {
          Dialogue.input(String.format("deop %s", player)).send();
        }
      }
    }

    /**
     * Makes a player an operator.
     *
     * @param player the player's name
     */
    @Registered("minecraft-java:op")
    @Help("Makes a player an operator.")
    record Op(@NonNull @Help("the player's name") String player) implements Command<List<String>> {

      @Override
      public List<String> run(@NonNull List<String> operators) {
        return operators.contains(player)
            ? operators
            : Stream.concat(operators.stream(), Stream.of(player)).toList();
      }
    }

    /**
     * Makes a player no longer an operator.
     *
     * @param player the player's name
     */
    @Registered("minecraft-java:deop")
    @Help("Makes a player no longer an operator.")
    record Deop(@NonNull @Help("the player's name") String player) implements Command<List<String>> {

      @Override
      public List<String> run(@NonNull List<String> operators) {
        return operators.stream().filter(each -> !each.equals(player)).toList();
      }
    }
  }

  /**
   * The players who may join a server while its whitelist is on, by name, in
   * the order they were added: a parameter users set, with the commands
   * {@code minecraft-java:whitelist-add} and
   * {@code minecraft-java:whitelist-remove}. Whether the whitelist is on is
   * {@code server.properties}' own {@code white-list}.
   */
  @Parameter("whitelist")
  interface Whitelisted extends Document<List<String>> {

    /**
     * Returns the whitelist until users set one.
     *
     * @return no one
     */
    @Override
    default List<String> get() {
      return List.of();
    }

    /**
     * Types {@code whitelist add} for each listed player not held, then
     * {@code whitelist remove} for each held player who isn't listed.
     *
     * @param whitelisted the players who are to be on the whitelist
     * @param held        the players on it now
     * @throws IOException when a line can't be typed
     */
    default void retype(@NonNull List<String> whitelisted, @NonNull Collection<String> held) throws IOException {
      for (String player : whitelisted) {
        if (!held.contains(player)) {
          Dialogue.input(String.format("whitelist add %s", player)).send();
        }
      }
      for (String player : held) {
        if (!whitelisted.contains(player)) {
          Dialogue.input(String.format("whitelist remove %s", player)).send();
        }
      }
    }

    /**
     * Adds a player to the whitelist.
     *
     * @param player the player's name
     */
    @Registered("minecraft-java:whitelist-add")
    @Help("Adds a player to the whitelist.")
    record Add(@NonNull @Help("the player's name") String player) implements Command<List<String>> {

      @Override
      public List<String> run(@NonNull List<String> whitelisted) {
        return whitelisted.contains(player)
            ? whitelisted
            : Stream.concat(whitelisted.stream(), Stream.of(player)).toList();
      }
    }

    /**
     * Takes a player off the whitelist.
     *
     * @param player the player's name
     */
    @Registered("minecraft-java:whitelist-remove")
    @Help("Takes a player off the whitelist.")
    record Remove(@NonNull @Help("the player's name") String player) implements Command<List<String>> {

      @Override
      public List<String> run(@NonNull List<String> whitelisted) {
        return whitelisted.stream().filter(each -> !each.equals(player)).toList();
      }
    }
  }

  /**
   * A client's Worlds: each a folder in {@code saves/}, named by its World,
   * and each in the game's list of saves.
   */
  @Shaped({"saves", "{name}"})
  @Applies(environments = Environment.CLIENT)
  interface Saves extends Shaped.Folders.Of<World> {
  }
}
