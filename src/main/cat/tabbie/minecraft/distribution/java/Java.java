package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.distribution.Distribution;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.form.Form;
import cat.tabbie.sdk.form.Properties;
import cat.tabbie.sdk.metatabbie.Coat;
import cat.tabbie.sdk.metatabbie.Metatabbie;
import cat.tabbie.sdk.moment.Install;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Collared;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.target.Version;
import lombok.NonNull;

/**
 * The base of every Java Edition distribution, registered as
 * {@code minecraft-java:base}, so a declaration naming it names all of them.
 * Every Java distribution reads its catalog: Mojang's releases and snapshots.
 * Its outfits say what its servers and clients wear, and its shapes lay out
 * what every Java distribution keeps in the same place: its build, its
 * server's settings and its Worlds.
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
   * server's own settings are kept key by key, and every other key stays as
   * the file has it.
   */
  @Shaped("server")
  @Tracked
  @Applies(environments = Environment.SERVER)
  interface ServerProperties extends Shaped.File.Of<Properties>, Form.Keyed<ServerProperties.Settings> {

    /**
     * The server's own settings, by their keys in {@code server.properties}.
     * Each save's settings, such as its difficulty, are its World's.
     *
     * @param port       the port the server listens on
     * @param motd       the message shown in the server list
     * @param maxPlayers how many players may be on at once
     * @param onlineMode whether players are checked with Mojang's accounts
     */
    record Settings(
        @Form.Key("server-port") int port,
        @NonNull @Form.Key("motd") String motd,
        @Form.Key("max-players") int maxPlayers,
        @Form.Key("online-mode") boolean onlineMode) implements Metatabbie.Parameter {

      /**
       * Gives the defaults a new server's file holds.
       */
      public Settings() {
        this(25565, "A Minecraft Server", 20, true);
      }
    }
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
