# tabbie-minecraft

Tabbie's first-party Minecraft module: the content families and distributions of Minecraft's Java and Bedrock
editions, written as any extension is: against the published [tabbie-sdk](https://github.com/Jelatinone/tabbie-sdk),
with its processors checking every declaration and writing the registration index Tabbie loads it by.

## Contents

Each edition has a base that every distribution of it extends, laying out its build, its server's settings and its
Worlds. Kinds such as mod loaders and plugin servers are registered too, so a declaration naming one names every
distribution of that kind.

| Package | Contents |
|---|---|
| `cat.tabbie.minecraft.distribution.java` | `minecraft-java:base` and `minecraft-java:vanilla`, the kinds `minecraft-java:launcher` (mod loaders) and `minecraft-java:manager` (plugin servers), and Java Worlds |
| `cat.tabbie.minecraft.distribution.bedrock` | `minecraft-bedrock:base` and `minecraft-bedrock:vanilla`, the kind `minecraft-bedrock:manager` (plugin servers) with Endstone, Cloudburst Server, CloudburstMC's Nukkit, Nukkit-MOT and PowerNukkitX, and Bedrock Worlds |
| `cat.tabbie.minecraft.content` | Mods, plugins, datapacks, resource packs, behaviour packs and modpacks, and the `pack.mcmeta` and `manifest.json` forms their packs carry |

A Java server starts its jar with Java, stops and holds its saving through its console, asks once for Minecraft's
EULA, and keeps its operators. Its `server.properties` settings and each World's difficulty and game mode are
parameters a Coat or Collar sets.

## Requirements

- Java 25 or later; a Java 25 toolchain is provisioned automatically if none is installed.
- The SDK, from Maven Local while both are in development.

## Building

The module uses the SDK through its published builds. For a local snapshot of the SDK, publish it first:

```bash
cd ../sdk && ./gradlew publishToMavenLocal
```

Then build the module:

```bash
./gradlew build
```

The build formats sources with Spotless, then compiles, checking every declaration by the SDK's rules, and generates
Javadoc. There are no tests yet.
