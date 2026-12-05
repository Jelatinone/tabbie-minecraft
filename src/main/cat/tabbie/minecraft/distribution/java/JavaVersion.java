package cat.tabbie.minecraft.distribution.java;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cat.tabbie.sdk.target.Version;
import lombok.NonNull;

/**
 * A Java Edition version, read and ordered from its id alone, so any version
 * Mojang publishes is read and placed without a list of them.
 *
 * <p>
 * An id is read by the first of Java's {@link #FORMATS formats} it matches,
 * each a pattern and where a match falls: a release with a stage of its own,
 * a week snapshot, or an id from before 1.0. Ids order by era, then by the
 * release they are or lead to, then by stage (snapshot, pre-release, release
 * candidate, release), then within the stage. A new version of a known format
 * needs nothing new here; a new format is one more line.
 *
 * <p>
 * A week snapshot's id doesn't say which release it leads to, so the format
 * Mojang published them in from 2013 to 2025, retired when snapshots took
 * their release's own number in 2026, keeps the release each run of weeks led
 * to as {@link #RETIRED_WEEKS}. A week id after the retired format, which only
 * April Fools has used since, comes just before its year's second drop.
 *
 * @param id the version's id, as Mojang writes it
 */
public record JavaVersion(@NonNull String id) implements Version<JavaVersion> {

  /**
   * The eras before 1.0, in order: pre-Classic, Classic, Indev, Alpha and
   * Beta.
   */
  private static final Map<String, Integer> EARLY = Map.of("rd", 0, "c", 1, "inf", 2, "a", 3, "b", 4);

  /**
   * The era of ids since 1.0, after every earlier one.
   */
  private static final int MODERN = 5;

  /**
   * A release's stages, in order, the release itself last.
   */
  private static final Map<String, Integer> STAGES = Map.of("snapshot", 0, "pre", 1, "rc", 2);

  /**
   * The stage of a release itself.
   */
  private static final int RELEASED = 3;

  /**
   * The stage of a week id after the retired format, before its release's
   * every other stage.
   */
  private static final int AHEAD = -1;

  /**
   * The retired week-snapshot format: for each run of week snapshots, its last
   * week as {@code YYWW}, and the release it led to. A week snapshot of the
   * format leads to the first run ending at or after its week. It is complete:
   * nothing is added unless Mojang brings the format back.
   */
  private static final NavigableMap<Integer, String> RETIRED_WEEKS = new TreeMap<>(Map.ofEntries(
      Map.entry(1316, "1.5.2"), Map.entry(1326, "1.6.1"), Map.entry(1337, "1.6.4"), Map.entry(1343, "1.7.2"),
      Map.entry(1349, "1.7.3"), Map.entry(1407, "1.7.5"), Map.entry(1411, "1.7.6"), Map.entry(1419, "1.7.10"),
      Map.entry(1434, "1.8"), Map.entry(1514, "1.8.4"), Map.entry(1549, "1.8.9"), Map.entry(1607, "1.9"),
      Map.entry(1615, "1.9.3"), Map.entry(1621, "1.10"), Map.entry(1644, "1.11"), Map.entry(1650, "1.11.1"),
      Map.entry(1718, "1.12"), Map.entry(1731, "1.12.1"), Map.entry(1822, "1.13"), Map.entry(1833, "1.13.1"),
      Map.entry(1914, "1.14"), Map.entry(1946, "1.15"), Map.entry(2022, "1.16"), Map.entry(2030, "1.16.2"),
      Map.entry(2051, "1.16.5"), Map.entry(2120, "1.17"), Map.entry(2144, "1.18"), Map.entry(2207, "1.18.2"),
      Map.entry(2219, "1.19"), Map.entry(2224, "1.19.1"), Map.entry(2246, "1.19.3"), Map.entry(2307, "1.19.4"),
      Map.entry(2318, "1.20"), Map.entry(2335, "1.20.2"), Map.entry(2346, "1.20.3"), Map.entry(2414, "1.20.5"),
      Map.entry(2421, "1.21"), Map.entry(2440, "1.21.2"), Map.entry(2446, "1.21.4"), Map.entry(2510, "1.21.5"),
      Map.entry(2521, "1.21.6"), Map.entry(2537, "1.21.9"), Map.entry(2546, "1.21.11")));

  /**
   * Nothing to order by within a stage.
   */
  private static final Version.Number ZERO = new Version.Number(List.of(0));

  /**
   * Java's formats, each a pattern and where a match falls, tried in order.
   */
  private static final List<Format> FORMATS = List.of(
      // A release, such as 1.21.4 or 26.4
      new Format("(\\d+(?:\\.\\d+)+)", match -> new Place(MODERN, parseNumber(match.group(1)), RELEASED, ZERO, "")),

      // A release's stage, such as 1.20.5-pre1, 1.21-rc1 or 26.4-snapshot-10
      new Format("(\\d+(?:\\.\\d+)+)-(snapshot|pre|rc)-?(\\d+)", match -> new Place(MODERN,
          parseNumber(match.group(1)), STAGES.get(match.group(2)), parseNumber(match.group(3)), "")),

      // A week snapshot, such as 24w14a, or an April Fools one, such as 24w14potato
      new Format("(\\d\\d)w(\\d\\d)([a-z_]+)", match -> placeWeek(Integer.parseInt(match.group(1)),
          Integer.parseInt(match.group(2)), match.group(3))),

      // A pre-Classic build, named by its day of May 2009 and time, such as rd-132211, or its date, rd-20090515
      new Format("rd-(\\d{6}|\\d{8})", match -> new Place(EARLY.get("rd"), parseBuild(match.group(1)), 0, ZERO, "")),

      // An Indev build, named by its date, such as inf-20100618
      new Format("inf-(\\d{8})", match -> new Place(EARLY.get("inf"), parseNumber(match.group(1)), 0, ZERO, "")),

      // A Classic, Alpha or Beta version, such as c0.30_01c, a1.0.4 or b1.7.3
      new Format("(c|a|b)(\\d+(?:\\.\\d+)*)([a-z]?)(?:_(\\d+))?([a-z]?)", match -> new Place(EARLY.get(match
          .group(1)), parseNumber(match.group(2)), 0, parseNumber(Optional.ofNullable(match.group(4)).orElse("0")),
          match.group(3) + match.group(5)))
    );

  /**
   * Reads the id, keeping it as written.
   *
   * @throws IllegalArgumentException when it isn't a Java Edition version
   */
  public JavaVersion {
    place(id);
  }

  @Override
  public int compareTo(@NonNull JavaVersion other) {
    return place(id).compareTo(place(other.id));
  }

  /**
   * Finds where an id falls, by the first of Java's formats it matches.
   *
   * @param id the id
   * @return its place
   * @throws IllegalArgumentException when it matches none
   */
  private static Place place(String id) {
    return FORMATS.stream()
        .flatMap(format -> format.read(id).stream())
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException(String.format(
            "%s isn't a Java Edition version, such as 1.21.4, 26.4-pre-3 or 24w14a.", id)));
  }

  /**
   * Places a week snapshot: in the retired format, as a snapshot of the
   * release its run of weeks led to; after it, just before its year's second
   * drop.
   *
   * @param year   its year, two digits
   * @param week   its week of the year
   * @param letter its letter, or an April Fools one's word
   * @return its place
   */
  private static Place placeWeek(int year, int week, String letter) {
    Version.Number when = new Version.Number(List.of(year, week));
    return Optional.ofNullable(RETIRED_WEEKS.ceilingEntry(year * 100 + week))
        .map(run -> new Place(MODERN, parseNumber(run.getValue()), 0, when, letter))
        .orElseGet(() -> new Place(MODERN, new Version.Number(List.of(year, 2)), AHEAD, when, letter));
  }

  /**
   * Reads when a pre-Classic build was built, as a number ordering them: its
   * day of May 2009 and its time, from six digits such as {@code 132211} for
   * the 13th at 22:11, or its day alone from a whole date such as
   * {@code 20090515}.
   *
   * @param digits the six or eight digits it is named by
   * @return the number, such as {@code 13.2211}, or {@code 15.0} for a date
   */
  private static Version.Number parseBuild(String digits) {
    return digits.length() == 6
        ? new Version.Number(List.of(Integer.parseInt(digits.substring(0, 2)), Integer.parseInt(digits.substring(2))))
        : new Version.Number(List.of(Integer.parseInt(digits.substring(6)), 0));
  }

  /**
   * Reads dotted digits as a number.
   *
   * @param digits the digits, such as {@code 1.20.5}
   * @return the number
   */
  private static Version.Number parseNumber(String digits) {
    return Version.Number.parse(digits);
  }

  /**
   * One of Java's formats: a pattern an id matches whole, and where a match
   * falls.
   *
   * @param pattern the pattern
   * @param place   where a match falls
   */
  private record Format(@NonNull Pattern pattern, @NonNull Function<Matcher, Place> place) {

    /**
     * Makes a format from its pattern's text.
     *
     * @param pattern the pattern, as a regular expression
     * @param place   where a match falls
     */
    Format(String pattern, Function<Matcher, Place> place) {
      this(Pattern.compile(pattern), place);
    }

    /**
     * Reads an id in this format.
     *
     * @param id the id
     * @return where it falls, or empty when it isn't of this format
     */
    Optional<Place> read(String id) {
      Matcher match = pattern.matcher(id);
      return match.matches() ? Optional.of(place.apply(match)) : Optional.empty();
    }
  }

  /**
   * Where an id falls in Java Edition's order: its era, the release it is or
   * leads to, its stage, and what orders it within the stage.
   *
   * @param era     its era, ids since 1.0 last
   * @param release the release it is or leads to, or for an early id, its
   *                number
   * @param stage   snapshot, pre-release, release candidate or release
   * @param within  its count within the stage, a week snapshot's year and
   *                week, or an early id's {@code _NN}
   * @param mark    a week snapshot's letter or word, or an early id's letters
   */
  private record Place(int era, Version.Number release, int stage, Version.Number within, String mark)
      implements Comparable<Place> {

    /**
     * The order, part by part.
     */
    private static final Comparator<Place> ORDER = Comparator.comparingInt(Place::era)
        .thenComparing(Place::release)
        .thenComparingInt(Place::stage)
        .thenComparing(Place::within)
        .thenComparing(Place::mark);

    @Override
    public int compareTo(Place other) {
      return ORDER.compare(this, other);
    }
  }
}
