# JJTH Client — Blood Moon 1.0.0

Minecraft Java 1.21.11 / Fabric / Java 21. Custom HUD, cosmetics, emotes and client UI. This repository is a private release-preparation draft, not a verified public release.

## Build locally
Install Python 3.10+ and JDK 21+ (java and javac on PATH). Restore your original authorized `Tempest.jar` beside `build.py`. Its SHA-256 is `d7dbd9aa116b2c09baab0c4cc21ee9ae5b9998438dd11adf6e17efc0033f7633`. Do not commit it. This recovered-source project uses Python/Javac, not Gradle. Internet is needed for first build; game files are downloaded for compilation only.

```powershell
java -version
javac -version
python --version
python build.py --test
```

Output: `JJTH-Client-V1.0.0-Blood-Moon-Fabric-1.21.11.jar`. This filename is proposed branding, not evidence that the Blood Moon UI is implemented. Default build replaces selected classes; `python build.py --full --test` rebuilds all available classes and may differ from the original binary. Both require Tempest.jar. See [original notes](docs/ORIGINAL_BUILD_NOTES.md).

## Install (after verification)
Use Minecraft 1.21.11, Fabric Loader >=0.17.3 and Java >=21 as declared by the original JAR. Back up config/jjth and keep only one JJTH version in mods. Test a clean profile before release. Do not install Tempest.jar as an additional mod.

## Services
Looks and Team Rewards are separate workers. The team worker now requires a private TEAM_CODE_HASHES JSON array secret; without it redemption fails closed. Do not deploy over production without testing and preserving the database. See services/README.md.

## Licensing and release status
No project-wide license has been granted. See LICENSE-PENDING.md and THIRD_PARTY_NOTICES.md. Do not make public until ownership, source completeness, dependency redistribution and security are verified. See docs/RELEASE_CHECKLIST.md. Not affiliated with Mojang or Microsoft. Follow server rules.
