package cat.tabbie.minecraft.distribution.bedrock;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.distribution.Distribution;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.form.Properties;
import cat.tabbie.sdk.metatabbie.Inline;
import cat.tabbie.sdk.metatabbie.Parameter;
import cat.tabbie.sdk.modifier.Min;
import cat.tabbie.sdk.platform.Port;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Install;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;

/**
 * The base of every Bedrock Edition distribution, registered as
 * {@code minecraft-bedrock:base}, so a declaration naming it names all of
 * them. Every Bedrock distribution reads its versions as a
 * {@link BedrockVersion}: the Bedrock Dedicated Server's releases and
 * previews. Its shapes lay out what every Bedrock distribution keeps in the
 * same place: its build, its server's settings and its Worlds, of which a
 * server runs the one its {@code level-name} names.
 */
@Catalog(BedrockVersion.class)
@Registered("minecraft-bedrock:base")
public interface Bedrock extends Distribution {

  /**
   * The build: its archive at the root, named as the release's file, as it is
   * copied today. Unpacking it comes with Bedrock's own distributions.
   */
  @Install
  @Shaped("{name}")
  interface Release extends Shaped.File.Of<Archive> {
  }

  /**
   * A client's Worlds: each a folder in {@code minecraftWorlds/}, named by its
   * World.
   */
  @Shaped({"minecraftWorlds", "{name}"})
  @Applies(environments = Environment.CLIENT)
  interface MinecraftWorlds extends Shaped.Folders.Of<World> {
  }

  /**
   * What only a server has: its settings, and its Worlds.
   */
  @Applies(environments = Environment.SERVER)
  interface Server {

    /**
     * A server's settings, {@code server.properties}, kept with the Coat. The
     * server's own settings are its parameters, kept key by key, and every
     * other key stays as the file has it. Each save's settings are its World's:
     * {@code level-name} names the World, and writes its settings here beside
     * it, as {@link Inline @Inline} says.
     */
    @Shaped("server")
    @Tracked
    interface ServerProperties extends Shaped.File.Of<Properties> {

      /**
       * Returns the name shown in the server list.
       *
       * @return the name, "Dedicated Server" by default
       */
      @Parameter("server-name")
      default String serverName() {
        return "Dedicated Server";
      }

      /**
       * Returns the World the server runs: one the Cat holds, in
       * {@code worlds/}, written as its name, with its own settings beside it.
       * The player picks it, so it has no default.
       *
       * @return the World
       */
      @Parameter("level-name")
      @Inline
      World level();

      /**
       * Returns the IPv4 port the server listens on, claimed on the machine
       * before each start.
       *
       * @return the port, 19132 over UDP by default
       */
      @Parameter("server-port")
      default Port port() {
        return new Port(19132, Port.Protocol.UDP);
      }

      /**
       * Returns the IPv6 port the server listens on, claimed on the machine
       * before each start.
       *
       * @return the port, 19133 over UDP by default
       */
      @Parameter("server-portv6")
      default Port portV6() {
        return new Port(19133, Port.Protocol.UDP);
      }

      /**
       * Returns how many players may be on at once.
       *
       * @return the most players, 10 by default
       */
      @Parameter("max-players")
      @Min(1)
      default int maxPlayers() {
        return 10;
      }
    }

    /**
     * A server's Worlds: each a folder in {@code worlds/}, named by its World.
     * The server runs the one its {@code level-name} names.
     */
    @Shaped({"worlds", "{name}"})
    interface Worlds extends Shaped.Folders.Of<World> {
    }
  }
}
