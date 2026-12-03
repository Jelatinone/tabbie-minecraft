package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.distribution.Distribution;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.moment.Install;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Collared;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.target.Version;

/**
 * The base of every Java Edition distribution, registered as
 * {@code minecraft-java:base}, so a declaration naming it names all of them.
 * Every Java distribution reads its catalog: Mojang's releases and snapshots.
 * Its shapes lay out what every Java distribution keeps in the same place:
 * its build, its server's settings and its Worlds.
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
   * A server's settings, {@code server.properties}, kept with the Coat.
   */
  @Shaped("server.properties")
  @Tracked
  @Applies(environments = Environment.SERVER)
  interface ServerProperties extends Shaped.File {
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
}
