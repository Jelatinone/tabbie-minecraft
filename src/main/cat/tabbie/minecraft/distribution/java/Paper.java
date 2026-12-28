package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;

/**
 * Paper, a plugin server built on Spigot, registered as
 * {@code minecraft-java:paper}; never instantiated. It starts, stops and
 * holds as every Java server does, from its own jar. Its own settings files
 * are kept whole with the Coat, with nothing read from them. On its first
 * start, its launcher fetches and patches the game's jar into
 * {@code cache/}, {@code versions/} and {@code libraries/}, which are rebuilt,
 * so they aren't kept.
 */
@Registered("minecraft-java:paper")
public interface Paper extends Manager {

  /**
   * Bukkit's settings, {@code bukkit.yml}.
   */
  @Shaped(value = "bukkit", extension = "yml")
  @Tracked
  interface BukkitSettings extends Shaped.File {
  }

  /**
   * Spigot's settings, {@code spigot.yml}.
   */
  @Shaped(value = "spigot", extension = "yml")
  @Tracked
  interface SpigotSettings extends Shaped.File {
  }

  /**
   * The commands' aliases, {@code commands.yml}.
   */
  @Shaped(value = "commands", extension = "yml")
  @Tracked
  interface CommandAliases extends Shaped.File {
  }

  /**
   * The help pages' topics, {@code help.yml}.
   */
  @Shaped(value = "help", extension = "yml")
  @Tracked
  interface HelpTopics extends Shaped.File {
  }

  /**
   * The permissions players are given, {@code permissions.yml}.
   */
  @Shaped(value = "permissions", extension = "yml")
  @Tracked
  interface Permissions extends Shaped.File {
  }

  /**
   * Paper's own settings, in {@code config/}: those for the whole server, and
   * the defaults every World starts from.
   */
  @Shaped("config")
  @Tracked
  interface Config extends Shaped.Folder {
  }

  /**
   * Each World, with Paper's settings for it, on Paper and what extends it.
   * An addition is laid out wherever what it adds to is, whatever it's
   * written in, so its {@code @Applies} keeps it to Paper's Worlds.
   */
  @Applies(to = "minecraft-java:paper")
  interface SettingsInEachWorld extends World {

    /**
     * Paper's settings for this World, {@code paper-world.yml} in its folder,
     * over the defaults in {@code config/}.
     */
    @Shaped(value = "paper-world", extension = "yml")
    interface WorldSettings extends Shaped.File {
    }
  }

  /**
   * Each World's Nether and End before 26.1, which Paper kept in folders of
   * their own beside the World's, named after it. Since 26.1 they're inside
   * the World's folder, as the game keeps them, and Paper moves an older
   * World's in on its first start there.
   */
  @Catalog(JavaVersion.class)
  @Applies(before = "26.1")
  interface SplitDimensions {

    /**
     * A World's Nether, {@code <world>_nether}: one for each World, and part
     * of it, so it's kept and moved with it.
     */
    @Shaped("{world}_nether")
    interface Nether extends Shaped.Folder {
    }

    /**
     * A World's End, {@code <world>_the_end}: one for each World, and part of
     * it, as its Nether is.
     */
    @Shaped("{world}_the_end")
    interface End extends Shaped.Folder {
    }
  }
}
