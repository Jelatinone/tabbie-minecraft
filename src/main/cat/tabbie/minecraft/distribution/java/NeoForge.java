package cat.tabbie.minecraft.distribution.java;

import java.io.IOException;
import java.util.Map;

import cat.tabbie.sdk.catalog.Catalog;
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
 * NeoForge, a mod loader forked from Forge, registered as
 * {@code minecraft-java:neoforge}; never instantiated. Like Forge's, its
 * release publishes an installer: on each machine, core runs it once for each
 * release, and a server starts from the argument files it writes for each
 * platform.
 */
@Registered("minecraft-java:neoforge")
public interface NeoForge extends Launcher {

  /**
   * What only a NeoForge server has: how its installer runs, and how it
   * starts.
   */
  @Applies(environments = Environment.SERVER)
  interface Server {

    /**
     * Installs a NeoForge server once for each release on each machine: the
     * installer the release published, run headless in the folder it's laid
     * into.
     */
    interface InstallsServer extends NeoForge, At<Build> {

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
     * The folder the installer writes its argument files into: one, named for
     * the release, in {@code libraries/net/neoforged/neoforge/}, holding
     * {@code unix_args.txt} and {@code win_args.txt}.
     */
    @Shaped({"libraries", "net", "neoforged", "neoforge", "{name}"})
    interface Arguments extends Shaped.Folders {

      /**
       * Returns the argument file written for the platform the Cat runs on, as
       * {@code java} reads one: an {@code @} before its path from the Cat's
       * folder.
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
              "NeoForge's installer left %d folders of argument files, not one.", written.size()));
        }
        return String.format("@%s/%s", written.values().iterator().next().node().address().canonical(),
            Machine.current().platform().kernel() == Platform.Kernel.WINDOWS ? "win_args.txt" : "unix_args.txt");
      }
    }

    /**
     * The argument files' folder before 1.20.2, when NeoForge still kept them
     * under Forge's name, in {@code libraries/net/neoforged/forge/}.
     */
    @Catalog(JavaVersion.class)
    @Applies(before = "1.20.2")
    @Shaped({"libraries", "net", "neoforged", "forge", "{name}"})
    interface ArgumentsUnderForgesName extends Arguments {
    }

    /**
     * Starts a NeoForge server from its argument files, in place of the jar
     * every other Java server runs.
     */
    @Applies(to = "minecraft-java:neoforge")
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
}
