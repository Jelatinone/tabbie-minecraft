package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.SequencedMap;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.dialogue.Dialogue;
import cat.tabbie.sdk.distribution.Distribution;
import cat.tabbie.sdk.distribution.Hold;
import cat.tabbie.sdk.distribution.Resume;
import cat.tabbie.sdk.distribution.Start;
import cat.tabbie.sdk.distribution.Stop;
import cat.tabbie.sdk.failure.Refusal;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.form.Json;
import cat.tabbie.sdk.form.Properties;
import cat.tabbie.sdk.metatabbie.Coat;
import cat.tabbie.sdk.metatabbie.Home;
import cat.tabbie.sdk.metatabbie.Metatabbie;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.moment.Change;
import cat.tabbie.sdk.moment.Command;
import cat.tabbie.sdk.moment.Install;
import cat.tabbie.sdk.platform.Bytes;
import cat.tabbie.sdk.platform.Execution;
import cat.tabbie.sdk.platform.Port;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Collared;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.target.Version;
import cat.tabbie.sdk.tree.State;
import lombok.NonNull;

/**
 * The base of every Java Edition distribution, registered as
 * {@code minecraft-java:base}, so a declaration naming it names all of them.
 * Every Java distribution reads its catalog: Mojang's releases and snapshots.
 * Its outfits say what its servers and clients wear, and its shapes lay out
 * what every Java distribution keeps in the same place: its build, its
 * server's settings and its Worlds. A server starts its jar with Java, stops
 * and holds its saving through its console, asks once for Minecraft's EULA,
 * and keeps its operators.
 */
@Registered("minecraft-java:base")
public interface Java extends Distribution {

  /**
   * Lists every Java Edition version, oldest first, from the catalog bundled with
   * this module, {@code versions.json} beside this type.
   *
   * @return the versions, in release order
   * @throws IllegalStateException when the bundled catalog is missing or
   *                               can't be read
   */
  @Catalog
  static List<Version> versions() {
    InputStream json = Java.class.getResourceAsStream("versions.json");
    if (json == null) {
      throw new IllegalStateException("Java's bundled catalog, versions.json, is missing.");
    }
    try {
      return Version.read(json);
    } catch (IOException exception) {
      throw new IllegalStateException("Java's bundled catalog, versions.json, can't be read.", exception);
    }
  }

  /**
   * Starts a server: its jar, run with Java and as much heap as its memory
   * says, up once it says it's done.
   *
   * @param server the server's jar
   * @return the process core runs
   */
  @Start
  @Applies(environments = Environment.SERVER)
  default Start.Running start(@NonNull Server server) {
    return new Start.Running.Managed(Execution.of("java", String.format("-Xmx%dM", memory().in(Bytes.Unit.MEGABYTES)),
        "-jar", server.node().name(), "nogui"), "Done \\(");
  }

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
   * Asks a server to stop, saving its Worlds.
   *
   * @throws IOException when the line can't be typed
   */
  @Stop
  @Applies(environments = Environment.SERVER)
  default void stop() throws IOException {
    Dialogue.input("stop").send();
  }

  /**
   * Holds a server's saving: turns saving off, then saves everything, once
   * the server says it has.
   *
   * @return every file, safe to copy until the server resumes
   * @throws IOException when a line can't be typed, or the save isn't heard
   *                     in time
   */
  @Hold
  @Applies(environments = Environment.SERVER)
  default Hold.Held hold() throws IOException {
    Dialogue.input("save-off").send();
    Dialogue.input("save-all flush").send();
    Dialogue.await("Saved the game", Duration.ofMinutes(1)).send();
    return new Hold.Held.Everything();
  }

  /**
   * Resumes a server's saving after a hold.
   *
   * @throws IOException when the line can't be typed
   */
  @Resume
  @Applies(environments = Environment.SERVER)
  default void resume() throws IOException {
    Dialogue.input("save-on").send();
  }

  /**
   * Returns the players who may use every command on a server.
   *
   * @return the operators, none by default
   */
  @Parameter("operators")
  default Operators operators() {
    return new Operators(List.of());
  }

  /**
   * Makes a server's operators the ones its Coat lists, once it is up: those
   * listed whom {@code ops.json} doesn't hold are made operators, and those it
   * holds who aren't listed are no longer. Operators made in the game are read
   * back at stop once import arrives.
   *
   * @param ops the server's {@code ops.json}
   * @throws IOException when the file can't be read, or a line can't be typed
   */
  @Start.After
  @Applies(environments = Environment.SERVER)
  default void operate(@NonNull Ops ops) throws IOException {
    Set<String> held = ops.node().state() instanceof State.File
        ? Stream.of(ops.form().tree())
            .flatMap(tree -> tree.isArray() ? tree.values().stream() : Stream.empty())
            .map(entry -> entry.path("name").asString(""))
            .filter(player -> !player.isEmpty())
            .collect(Collectors.toSet())
        : Set.of();
    retype(held, operators().players());
  }

  /**
   * Types the change into a running server when its operators change.
   *
   * @param change the operators before and after
   * @throws IOException when a line can't be typed
   */
  @Parameter("operators")
  @Change.After
  @Applies(environments = Environment.SERVER)
  default void reoperate(@NonNull Change<Operators> change) throws IOException {
    retype(change.before().players(), change.after().players());
  }

  /**
   * Types {@code op} for each player wanted but not held, then {@code deop}
   * for each held but not wanted.
   */
  private void retype(Collection<String> held, Collection<String> wanted) throws IOException {
    for (String player : wanted) {
      if (!held.contains(player)) {
        Dialogue.input(String.format("op %s", player)).send();
      }
    }
    for (String player : held) {
      if (!wanted.contains(player)) {
        Dialogue.input(String.format("deop %s", player)).send();
      }
    }
  }

  /**
   * That Minecraft's EULA was accepted on this machine, and when; kept in
   * Home, so it is asked once for every server.
   *
   * @param accepted when it was accepted
   */
  @Home
  record EulaAccepted(@NonNull Instant accepted) implements Metatabbie {
  }

  /**
   * The players who may use every command on a server, by name.
   *
   * @param players the operators' names, in the order they were made
   */
  record Operators(@NonNull @Parameter List<String> players) {

    /**
     * Copies the names.
     */
    public Operators {
      players = List.copyOf(players);
    }

    /**
     * Makes a player an operator.
     *
     * @param player the player's name
     * @return the operators, with the player
     */
    @Command
    public Operators op(@NonNull String player) {
      return players.contains(player)
          ? this
          : new Operators(Stream.concat(players.stream(), Stream.of(player)).toList());
    }

    /**
     * Makes a player no longer an operator.
     *
     * @param player the player's name
     * @return the operators, without the player
     */
    @Command
    public Operators deop(@NonNull String player) {
      return new Operators(players.stream().filter(each -> !each.equals(player)).toList());
    }
  }

  /**
   * A server's build: the jar at its root, named as the release's file.
   */
  @Install
  @Shaped(value = "%s", extension = "jar")
  @Applies(environments = Environment.SERVER)
  interface Server extends Shaped.File.Of<Archive> {
  }

  /**
   * A client's build: the jar in {@code versions/}, named as the release's
   * file.
   */
  @Install
  @Shaped(value = {"versions", "%s"}, extension = "jar")
  @Applies(environments = Environment.CLIENT)
  interface Client extends Shaped.File.Of<Archive> {
  }

  /**
   * A server's settings, {@code server.properties}, kept with the Coat. The
   * server's own settings are its parameters, kept key by key, and every
   * other key stays as the file has it. Each save's settings, such as its
   * difficulty, are its World's, written here from the World the server runs.
   */
  @Shaped("server")
  @Tracked
  @Applies(environments = Environment.SERVER)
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
    @Parameter(value = "max-players", min = 0)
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
     * Writes the World the server runs before each start: its name as
     * {@code level-name}, and its difficulty and game mode. They are the
     * World's, so they never reach the Coat.
     *
     * @param outfit what the server wears
     * @throws IOException when the file can't be written
     */
    @Start.Before
    default void world(@NonNull ServerOutfit outfit) throws IOException {
      World main = outfit.main();
      SequencedMap<String, Object> keys = new LinkedHashMap<>();
      keys.put("level-name", main.name());
      keys.put("difficulty", main.difficulty());
      keys.put("gamemode", main.gameMode());
      write(form().with(keys));
    }
  }

  /**
   * A server's {@code eula.txt}, written from the acceptance kept in Home,
   * which is asked for once.
   */
  @Shaped(value = "eula", extension = "txt")
  @Applies(environments = Environment.SERVER)
  interface Eula extends Shaped.File.Of<Properties> {

    /**
     * Asks for Minecraft's EULA the first time a server starts on this
     * machine, keeps the answer in Home, and writes it.
     *
     * @param accepted the acceptance kept in Home
     * @throws IOException when the question can't be asked, or the file
     *                     can't be written
     */
    @Start.Before
    default void agree(@NonNull Metatabbie.Document<EulaAccepted> accepted) throws IOException {
      if (accepted.get().isEmpty() && Dialogue.consent(
          "Do you accept Minecraft's EULA (https://aka.ms/MinecraftEULA)?").send() == Dialogue.Consent.YES) {
        accepted.put(new EulaAccepted(Instant.now()));
      }
      write(form().with(Map.of("eula", accepted.get().isPresent())));
    }

    /**
     * The server starts only once Minecraft's EULA is accepted.
     *
     * @param accepted the acceptance kept in Home
     * @return whether it is
     */
    @Start.Before
    default boolean accepted(@NonNull Optional<EulaAccepted> accepted) {
      return accepted.isPresent();
    }

    /**
     * A server that started has eula.txt saying the EULA is accepted.
     *
     * @return whether it does
     * @throws Refusal when the file's value isn't true or false
     */
    @Start.After
    default boolean written() throws Refusal {
      return form().value("eula", boolean.class).orElse(false);
    }
  }

  /**
   * A server's {@code ops.json}, where the game keeps its operators.
   */
  @Shaped("ops")
  @Applies(environments = Environment.SERVER)
  interface Ops extends Shaped.File.Of<Json> {
  }

  /**
   * A server's Worlds: each a folder at its root, named by its Collar.
   */
  @Shaped("%s")
  @Applies(environments = Environment.SERVER)
  interface Levels extends Shaped.Folders.Of<@Collared World> {
  }

  /**
   * A client's Worlds: each a folder in {@code saves/}, named by its Collar.
   */
  @Shaped({"saves", "%s"})
  @Applies(environments = Environment.CLIENT)
  interface Saves extends Shaped.Folders.Of<@Collared World> {
  }

  /**
   * What a server wears: its main World, the one it runs.
   *
   * @param main the World the server runs
   */
  @Applies(environments = Environment.SERVER)
  record ServerOutfit(@NonNull World main) implements Coat.Outfit {
  }

  /**
   * What a client wears: its saves, any number of Java Worlds.
   *
   * @param saves the Worlds the client keeps
   */
  @Applies(environments = Environment.CLIENT)
  record ClientOutfit(@NonNull List<World> saves) implements Coat.Outfit {
  }
}
