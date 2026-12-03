/**
 * Tabbie's first-party Minecraft module: the content families and
 * distributions of Minecraft's Java and Bedrock editions, written as any
 * extension is. It requires the SDK, and compiles with the SDK's processors on
 * its processor path, which write the registration index core reads, so core
 * loads it as it loads any other module.
 *
 * <p>
 * Each package is exported, so other modules can name its families,
 * distributions and Worlds, and redefine their shapes, and the registry can
 * call its contributions. Each edition has a base every distribution of it
 * extends, registered as the edition's group, laying out their build, their
 * server's settings and their Worlds. Typed documents, such as a pack's
 * manifest, extend the SDK's JSON form.
 */
module cat.tabbie.minecraft {
  requires cat.tabbie.sdk;
  requires static lombok;

  exports cat.tabbie.minecraft.content;
  exports cat.tabbie.minecraft.distribution.bedrock;
  exports cat.tabbie.minecraft.distribution.java;
}
