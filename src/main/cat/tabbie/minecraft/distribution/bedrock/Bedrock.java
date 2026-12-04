package cat.tabbie.minecraft.distribution.bedrock;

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
 * The base of every Bedrock Edition distribution, registered as
 * {@code minecraft-bedrock:base}, so a declaration naming it names all of
 * them. Every Bedrock distribution reads its catalog: the Bedrock Dedicated
 * Server's releases and previews. Its outfits say what its servers and
 * clients wear, and its shapes lay out what every Bedrock distribution keeps
 * in the same place: its build, its server's settings and its Worlds.
 */
@Registered("minecraft-bedrock:base")
public interface Bedrock extends Distribution {

  /**
   * Lists every Bedrock Dedicated Server version, oldest first, from the catalog bundled with
   * this module, {@code versions.json} beside this type.
   *
   * @return the versions, in release order
   * @throws IllegalStateException when the bundled catalog is missing or
   *                               can't be read
   */
  @Catalog
  static List<Version> versions() {
    InputStream json = Bedrock.class.getResourceAsStream("versions.json");
    if (json == null) {
      throw new IllegalStateException("Bedrock's bundled catalog, versions.json, is missing.");
    }
    try {
      return Version.read(json);
    } catch (IOException exception) {
      throw new IllegalStateException("Bedrock's bundled catalog, versions.json, can't be read.", exception);
    }
  }

  /**
   * The build: its archive at the root, named as the release's file, as it is
   * copied today. Unpacking it comes with Bedrock's own distributions.
   */
  @Install
  @Shaped("%s")
  interface Release extends Shaped.File.Of<Archive> {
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
     *
     * @param name       the name shown in the server list
     * @param port       the IPv4 port the server listens on
     * @param maxPlayers how many players may be on at once
     */
    record Settings(
        @NonNull @Form.Key("server-name") String name,
        @Form.Key("server-port") int port,
        @Form.Key("max-players") int maxPlayers) implements Metatabbie.Parameter {

      /**
       * Gives the defaults a new server's file holds.
       */
      public Settings() {
        this("Dedicated Server", 19132, 10);
      }
    }
  }

  /**
   * A server's Worlds: each a folder in {@code worlds/}, named by its Collar.
   */
  @Shaped({"worlds", "%s"})
  @Applies(environments = Environment.SERVER)
  interface Worlds extends Shaped.Folders.Of<@Collared World> {
  }

  /**
   * A client's Worlds: each a folder in {@code minecraftWorlds/}, named by its
   * Collar.
   */
  @Shaped({"minecraftWorlds", "%s"})
  @Applies(environments = Environment.CLIENT)
  interface MinecraftWorlds extends Shaped.Folders.Of<@Collared World> {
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
   * What a client wears: its saves, any number of Bedrock Worlds.
   *
   * @param saves the Worlds the client keeps
   */
  @Applies(environments = Environment.CLIENT)
  record ClientOutfit(@NonNull List<World> saves) implements Coat.Outfit {
  }
}
