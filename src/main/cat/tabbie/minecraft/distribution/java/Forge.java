package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.util.Map;

import cat.tabbie.sdk.catalog.Catalog;
import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.moment.At;
import cat.tabbie.sdk.moment.Build;
import cat.tabbie.sdk.moment.Start;
import cat.tabbie.sdk.platform.Bytes;
import cat.tabbie.sdk.platform.Execution;
import cat.tabbie.sdk.platform.Machine;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.rule.Require;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.target.Platform;
import lombok.NonNull;

/**
 * Forge, a mod loader, registered as {@code minecraft-java:forge}; never
 * instantiated. Its release publishes an installer rather than a server: on
 * each machine, core runs it once for each release, and every Cat on the
 * release has what it leaves. From 1.17, a server starts from the argument
 * files the installer writes for each platform; before, from the jar it
 * leaves at the root.
 */
@Registered("minecraft-java:forge")
public interface Forge extends Launcher {

  /**
   * What only a Forge server has: how its installer runs, and how it starts.
   */
  @Applies(environments = Environment.SERVER)
  interface Server {

    /**
     * Installs a Forge server once for each release on each machine: the
     * installer the release published, run headless in the folder it's laid
     * into.
     */
    interface InstallsServer extends Forge, At<Build> {

      /**
       * Returns the installer: the release's own file, laid in where a
       * server's jar goes.
       *
       * @return the installer
       */
      @Require(Java.Server.ServerExecutable.class)
      Java.Server.ServerExecutable installer();

      /**
       * Runs the installer for a server.
       *
       * @param build the build
       * @return the installer's run
       */
      @Override
      default Build at(@NonNull Build build) {
        return new Build.Running(Execution.of("java", "-jar", installer().node().name(), "--installServer"));
      }
    }

    /**
     * How a server starts from 1.17: from the argument files the installer
     * writes, one for each platform.
     */
    @Catalog(JavaVersion.class)
    @Applies(since = "1.17")
    interface FromArguments {

      /**
       * The folder the installer writes its argument files into: one, named
       * for the release, in {@code libraries/net/minecraftforge/forge/},
       * holding {@code unix_args.txt} and {@code win_args.txt}.
       */
      @Shaped({"libraries", "net", "minecraftforge", "forge", "{name}"})
      interface Arguments extends Shaped.Folders {

        /**
         * Returns the argument file written for the platform the Cat runs on,
         * as {@code java} reads one: an {@code @} before its path from the
         * Cat's folder.
         *
         * @return the argument: {@code @}, the release's folder, and
         *         {@code unix_args.txt} or {@code win_args.txt}
         * @throws IOException when the installer left no folder of argument
         *                     files, or several, or no Cat runs here
         */
        default String argument() throws IOException {
          Map<String, ? extends Shaped.Folder> written = folders();
          if (written.size() != 1) {
            throw new IOException(String.format(
                "Forge's installer left %d folders of argument files, not one.", written.size()));
          }
          return String.format("@%s/%s", written.values().iterator().next().node().address().canonical(),
              Machine.current().platform().kernel() == Platform.Kernel.WINDOWS ? "win_args.txt" : "unix_args.txt");
        }
      }

      /**
       * Starts a Forge server from its argument files, in place of the jar
       * every other Java server runs.
       */
      @Applies(to = "minecraft-java:forge")
      interface StartsFromArguments extends Java.Server.ServerOnStart {

        /**
         * Returns the folder of the installer's argument files.
         *
         * @return the folder
         */
        @Require(Arguments.class)
        Arguments arguments();

        /**
         * Runs Java with the argument file written for this platform.
         *
         * @param start the start
         * @return what core runs
         * @throws IOException when the argument file can't be told
         */
        @Override
        default Start at(@NonNull Start start) throws IOException {
          return new Start.Running.Managed(Execution.of(
              "java",
              "-Xmx%dM".formatted(memory().in(Bytes.Unit.MEGABYTES)),
              arguments().argument(),
              "nogui"),
              "Done \\(");
        }
      }
    }

    /**
     * How a server starts before 1.17: from the jar the installer leaves at
     * the root.
     */
    @Catalog(JavaVersion.class)
    @Applies(before = "1.17")
    interface FromJar {

      /**
       * The jar the installer leaves at the root, {@code forge-<version>.jar}
       * or {@code forge-<version>-universal.jar}: one, beside the game's own
       * server jar, which starts the game without Forge.
       */
      @Shaped(value = "forge-{name}", extension = "jar")
      interface Launches extends Shaped.Files.Of<Archive> {

        /**
         * Returns the jar's name.
         *
         * @return the name, such as {@code forge-1.12.2-14.23.5.2860.jar}
         * @throws IOException when the installer left no such jar, or several
         */
        default String name() throws IOException {
          Map<String, Shaped.File.Of<Archive>> left = files();
          if (left.size() != 1) {
            throw new IOException(String.format("Forge's installer left %d jars to start, not one.", left.size()));
          }
          return left.values().iterator().next().node().name();
        }
      }

      /**
       * Starts a Forge server from the jar its installer left, in place of the
       * jar every other Java server runs.
       */
      @Applies(to = "minecraft-java:forge")
      interface StartsFromJar extends Java.Server.ServerOnStart {

        /**
         * Returns the jar the installer left.
         *
         * @return the jar
         */
        @Require(Launches.class)
        Launches launches();

        /**
         * Runs the jar.
         *
         * @param start the start
         * @return what core runs
         * @throws IOException when the jar can't be told
         */
        @Override
        default Start at(@NonNull Start start) throws IOException {
          return new Start.Running.Managed(Execution.of(
              "java",
              "-Xmx%dM".formatted(memory().in(Bytes.Unit.MEGABYTES)),
              "-jar",
              launches().name(),
              "nogui"),
              "Done \\(");
        }
      }
    }
  }
}
