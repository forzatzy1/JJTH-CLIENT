# JJTH Client 1.0.0 • Minecraft Java 1.21.11

Use the Fabric profile for Minecraft 1.21.11 with Java 21. Close Minecraft, back up config/jjth, and replace the previous JJTH mod in mods. Keep only one JJTH version installed. The release includes its existing nested Fabric and HUD dependencies. Access the wallet from the coin button in the JJTH menu.

## Build the mod

Install a JDK 21 or newer with java and javac on PATH and Python 3.10 or newer. Run the following in this directory.

    python build.py --test

The script downloads the official game client, intermediary mappings and compile libraries into cache, then builds JJTH-Client-V1.0.0-Team-Fabric-1.21.11.jar. The first run requires internet access. The game client is for compilation only. The smoke tests use synthetic codes and never contact the live redemption endpoint.

The archive contains recovered Java sources for the mod, in Fabric intermediary names. Some classes were reconstructed from the Tempest build, so variable names and formatting differ from the original development project. Tempest.jar supplies the previous packaged game-independent assets, nested third-party libraries and unchanged compiled classes. It is build input, not an additional file to install. Files in src/main/resources override matching entries in that JAR.

The default build compiles all sources and replaces the changed classes, retaining the existing compiled implementations elsewhere. To edit any other class, add its simple name to the names set in build.py or run the full rebuild.

    python build.py --full --test

Both paths were compiled and smoke tested with JDK 25 targeting Java 21. Test inside Minecraft before distribution. The nested library sources and the Minecraft game are not included.

## Shop and sync

* The snowman font glyph appears on the name tag and Tab for players matched by JJTH sharing. Players must enable sharing and the viewer must allow other looks. Server-specific custom labels can bypass the standard Minecraft renderer.
* The animated capes cost 70 coins each. Studio, Classic and Custom remain free. Each shield skin costs 75 coins. Particle cosmetics, including Spirit Festival pets, cost 100 coins each. Select a priced item twice to confirm. Owned items can be used again without another charge.
* Purchases and balances are local to config/jjth/coins.properties, keyed by launcher UUID. Old server wallets and saves from a different UUID are separate. Back up this file when moving computers. If a redemption is interrupted, retry the same code from the same installation with this file intact.
* The team service grants 999,999 coins once per code and once per submitted account identifier. Only the redemption service receives the team code over HTTPS. It stores a ticket hash, a hash derived from the account UUID, and a receipt. The account identifier is supplied by the mod. This is not a Microsoft login verification or a server-authoritative economy. Modified clients and edited saves can defeat client-side restrictions.
* services contains the worker sources and schemas for the existing Looks relay and Team Rewards. They use separate databases. The private list of codes is deliberately excluded. Preserve the deployed database to retain the redemption history.
