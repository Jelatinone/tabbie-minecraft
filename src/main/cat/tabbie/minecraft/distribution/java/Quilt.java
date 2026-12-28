package cat.tabbie.minecraft.distribution.java;


import cat.tabbie.sdk.form.Archive;
import cat.tabbie.sdk.moment.At;
import cat.tabbie.sdk.moment.Build;
import cat.tabbie.sdk.moment.Start;
import cat.tabbie.sdk.platform.Bytes;
import cat.tabbie.sdk.platform.Execution;
import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.rule.Require;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.target.Applies;
import cat.tabbie.sdk.target.Environment;
import cat.tabbie.sdk.target.Target;
import lombok.NonNull;

/**
 * Quilt, a mod loader, registered as {@code minecraft-java:quilt}; never
 * instantiated. Its release publishes an installer: on each machine, core runs
 * it once for each release, which fetches the game's server and Quilt's
 * libraries and leaves a launcher jar, which a server starts from.
 */
@Registered("minecraft-java:quilt")
public interface Quilt extends Launcher {

  /**
   * What only a Quilt server has: how its installer runs, and how it starts.
   */
  @Applies(environments = Environment.SERVER)
  interface Server {

    /**
     * Installs a Quilt server once for each release on each machine: the
     * installer the release published, run for the game's version the release
     * is built for, fetching the game's server, into the folder it's laid
     * into. The installer picks the loader's version, since nothing yet says
     * the release's own.
     */
    interface InstallsServer extends Quilt, At<Build> {

      /**
       * Returns the installer: the release's own file, laid in where a
       * server's jar goes.
       *
       * @return the installer
       */
      @Require(Java.Server.ServerExecutable.class)
      Java.Server.ServerExecutable installer();

      /**
       * Runs the installer for a server of the game's version the release is
       * built for, unless an {@code At} before this one said what runs.
       *
       * @param build the build
       * @return the installer's run
       */
      @Override
      default Build at(@NonNull Build build) {
        return switch (build) {
          // TODO: Pass the loader's version, the installer's second argument, once a release says its own version.
          //  Until then the installer picks the newest stable loader, which may not be the release's.
          case Build.Unsaid(Target target) -> new Build.Running(Execution.of("java", "-jar",
              installer().node().name(), "install", "server", target.version().id(), "--download-server",
              "--install-dir=."));
          case Build.Running running -> running;
        };
      }
    }

    /**
     * The launcher jar the installer leaves, {@code quilt-server-launch.jar}.
     */
    @Shaped(value = "quilt-server-launch", extension = "jar")
    interface Launch extends Shaped.File.Of<Archive> {
    }

    /**
     * Starts a Quilt server from its launcher, in place of the jar every other
     * Java server runs.
     */
    @Applies(to = "minecraft-java:quilt")
    interface StartsFromLaunch extends Java.Server.ServerOnStart {

      /**
       * Returns the launcher the installer left.
       *
       * @return the launcher
       */
      @Require(Launch.class)
      Launch launch();

      /**
       * Runs the launcher.
       *
       * @param start the start
       * @return what core runs
       */
      @Override
      default Start at(@NonNull Start start) {
        return new Start.Running.Managed(Execution.of(
            "java",
            "-Xmx%dM".formatted(memory().in(Bytes.Unit.MEGABYTES)),
            "-jar",
            launch().node().name(),
            "nogui"),
            "Done \\(");
      }
    }
  }
}
