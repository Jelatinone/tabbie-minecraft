package cat.tabbie.minecraft.distribution.bedrock;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;

import cat.tabbie.sdk.target.Version;
import lombok.NonNull;

/**
 * A Bedrock Edition version, read and ordered from its id alone, so any
 * version Mojang publishes is read and placed without a list of them.
 *
 * <p>
 * Three dotted parts are a release line, such as {@code 1.21.90}, and four a
 * build of one, such as {@code 1.21.90.3}. A build numbered 20 or more is a
 * preview, which comes before its line's release, as Mojang numbers them:
 * {@code 1.21.90.26} comes before {@code 1.21.90.3}. Within a line, its
 * previews come first, then the line itself, then its release builds, so
 * {@code @Applies(since = "1.21.90")} holds from the line's release on. The
 * id is kept as written, since builds such as {@code 1.19.10.03} are named
 * so.
 *
 * @param id the version's id, as Mojang writes it
 */
public record BedrockVersion(@NonNull String id) implements Version<BedrockVersion> {

  /**
   * A line of three dotted numbers, or a build of four.
   */
  private static final Pattern FORMAT = Pattern.compile("\\d+\\.\\d+\\.\\d+(?:\\.\\d+)?");

  /**
   * The first build number of a preview.
   */
  private static final int PREVIEW = 20;

  /**
   * Where a preview falls within its line: first.
   */
  private static final int PREVIEWED = 0;

  /**
   * Where the line itself falls within it: after its previews.
   */
  private static final int LINE = 1;

  /**
   * Where a release build falls within its line: after the line itself.
   */
  private static final int RELEASED = 2;

  /**
   * Reads the id, keeping it as written.
   *
   * @throws IllegalArgumentException when it isn't three or four dotted
   *                                  numbers
   */
  public BedrockVersion {
    place(id);
  }

  @Override
  public int compareTo(@NonNull BedrockVersion other) {
    return place(id).compareTo(place(other.id));
  }

  /**
   * Finds where an id falls: its line, where within the line, and its build.
   *
   * @param id the id
   * @return its place
   * @throws IllegalArgumentException when it isn't three or four dotted
   *                                  numbers
   */
  private static Place place(String id) {
    if (!FORMAT.matcher(id).matches()) {
      throw new IllegalArgumentException(String.format(
          "%s isn't a Bedrock Edition version, such as 1.21.90 or 1.21.90.3.", id));
    }
    List<Integer> parts = Version.Number.parse(id).parts();
    Version.Number line = new Version.Number(parts.subList(0, 3));
    if (parts.size() == 3) {
      return new Place(line, LINE, 0);
    }
    int build = parts.get(3);
    return new Place(line, build >= PREVIEW ? PREVIEWED : RELEASED, build);
  }

  /**
   * Where an id falls in Bedrock Edition's order.
   *
   * @param line  the release line it is, or is a build of
   * @param rank  a preview, the line itself, or a release build
   * @param build its build number, 0 for a line
   */
  private record Place(Version.Number line, int rank, int build) implements Comparable<Place> {

    /**
     * The order, part by part.
     */
    private static final Comparator<Place> ORDER = Comparator.comparing(Place::line)
        .thenComparingInt(Place::rank)
        .thenComparingInt(Place::build);

    @Override
    public int compareTo(Place other) {
      return ORDER.compare(this, other);
    }
  }
}
