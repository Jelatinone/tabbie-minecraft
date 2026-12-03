package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.distribution.Distributable;
import cat.tabbie.sdk.distribution.Distribution;
import cat.tabbie.sdk.meta.action.Base;
import cat.tabbie.sdk.meta.action.Place;
import cat.tabbie.sdk.meta.attribute.Applies;
import cat.tabbie.sdk.meta.attribute.Subject;
import cat.tabbie.sdk.meta.registry.Registered;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.target.Version;
import cat.tabbie.sdk.tree.Namespace;
import cat.tabbie.sdk.tree.Node;
import cat.tabbie.sdk.tree.Rule;
import lombok.NonNull;

/**
 * The base of every Java Edition distribution, registered as
 * {@code minecraft-java:base}, so a declaration naming it names all of them.
 * Every Java distribution reads its catalog: Mojang's releases and snapshots.
 * It gives every Java Cat's root its permissions, and places what every Java
 * distribution keeps in the same place: its Worlds and its own files.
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
   * Gives a Java Cat's root every permission, on every Java
   * distribution; places tighten from there.
   *
   * @param context the Cat's root
   * @return every permission
   */
  @Base
  @Applies(to = "minecraft-java:base")
  static Set<Rule.Permission> base(@NonNull Base.Context context) {
    return Set.of(Rule.Permission.values());
  }

  /**
   * Places namespaces in {@code saves/}, where a Java client keeps each World
   * in a directory of its own.
   *
   * @param context the Cat's root
   * @return the directory accepting namespaces
   */
  @Place
  @Subject(Namespace.class)
  @Applies(to = "minecraft-java:base", environments = Environment.CLIENT)
  static Node.Directory placeSavesRoot(@NonNull Place.Context context) {
    return context.head().directory("saves");
  }

  /**
   * Places namespaces at the root, where a Java server keeps each World in a
   * directory named by its {@code level-name}.
   *
   * @param context the Cat's root
   * @return the root, accepting namespaces
   */
  @Place
  @Subject(Namespace.class)
  @Applies(to = "minecraft-java:base", environments = Environment.SERVER)
  static Node.Directory placeLevelsRoot(@NonNull Place.Context context) {
    return context.head();
  }

  /**
   * Places a client release's distributables in {@code versions/}, where a
   * launcher reads them.
   *
   * @param context the Cat's root
   * @return the directory accepting distributables
   */
  @Place
  @Subject(Distributable.class)
  @Applies(to = "minecraft-java:base", environments = Environment.CLIENT)
  static Node.Directory placeVersionsRoot(@NonNull Place.Context context) {
    return context.head().directory("versions");
  }

  /**
   * Places a server release's distributables at the root, beside the files
   * they run with.
   *
   * @param context the Cat's root
   * @return the root, accepting distributables
   */
  @Place
  @Subject(Distributable.class)
  @Applies(to = "minecraft-java:base", environments = Environment.SERVER)
  static Node.Directory placeServerRoot(@NonNull Place.Context context) {
    return context.head();
  }
}
