package cat.tabbie.minecraft.distribution.java;

import cat.tabbie.sdk.registry.Registered;
import cat.tabbie.sdk.shape.Shaped;
import cat.tabbie.sdk.shape.Tracked;

/**
 * Purpur, a fork of {@link Paper} with more settings of its own, registered
 * as {@code minecraft-java:purpur}; never instantiated. Everything said of
 * Paper holds for it, since it extends Paper.
 */
@Registered("minecraft-java:purpur")
public interface Purpur extends Paper {

  /**
   * Purpur's own settings, {@code purpur.yml}, kept whole with the Coat.
   */
  @Shaped(value = "purpur", extension = "yml")
  @Tracked
  interface PurpurSettings extends Shaped.File {
  }
}
