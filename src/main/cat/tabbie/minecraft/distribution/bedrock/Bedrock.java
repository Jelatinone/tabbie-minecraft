package cat.tabbie.minecraft.distribution.bedrock;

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
 * The base of every Bedrock Edition distribution, registered as
 * {@code minecraft-bedrock:base}, so a declaration naming it names all of
 * them. Every Bedrock distribution reads its catalog: the Bedrock Dedicated
 * Server's releases and previews. It gives every Bedrock Cat's root its
 * permissions, and places what every Bedrock distribution keeps in the same
 * place: its Worlds and its own files.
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
   * Gives a Bedrock Cat's root every permission, on every Bedrock
   * distribution; places tighten from there.
   *
   * @param context the Cat's root
   * @return every permission
   */
  @Base
  @Applies(to = "minecraft-bedrock:base")
  static Set<Rule.Permission> base(@NonNull Base.Context context) {
    return Set.of(Rule.Permission.values());
  }

  /**
   * Places namespaces in {@code minecraftWorlds/}, where a Bedrock client
   * keeps each World in a directory of its own.
   *
   * @param context the Cat's root
   * @return the directory accepting namespaces
   */
  @Place
  @Subject(Namespace.class)
  @Applies(to = "minecraft-bedrock:base", environments = Environment.CLIENT)
  static Node.Directory placeMinecraftWorldsRoot(@NonNull Place.Context context) {
    return context.head().directory("minecraftWorlds");
  }

  /**
   * Places namespaces in {@code worlds/}, where a Bedrock server keeps each
   * World in a directory named by its {@code level-name}.
   *
   * @param context the Cat's root
   * @return the directory accepting namespaces
   */
  @Place
  @Subject(Namespace.class)
  @Applies(to = "minecraft-bedrock:base", environments = Environment.SERVER)
  static Node.Directory placeWorldsRoot(@NonNull Place.Context context) {
    return context.head().directory("worlds");
  }

  /**
   * Places a release's distributables at the root, beside the files they run
   * with.
   *
   * @param context the Cat's root
   * @return the root, accepting distributables
   */
  @Place
  @Subject(Distributable.class)
  @Applies(to = "minecraft-bedrock:base")
  static Node.Directory placeReleaseRoot(@NonNull Place.Context context) {
    return context.head();
  }
}
