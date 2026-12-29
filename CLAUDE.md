# Cadencia

Independent client mod for Minecraft 26.4.1. Read `.claude/rules/`, [status](docs/ESTADO.md), [plan](docs/PLAN.md) and [porting](docs/PORTING-26.4.1.md).
Keep Couchcraft, its Radiante worktree and Radiante independent. No changes to their sources, profiles, saves or Prism.

## Commands (Windows, JDK 25)

- `./gradlew.bat build` runs unit tests, real mixin application, compatTest and Checkstyle.
- `./gradlew.bat build "-PcouchJar=../Couchcraft/build/libs/couchcraft-0.8.0-beta.1.jar"` includes Couchcraft in compatTest.
- `./gradlew.bat runClient -Pprofile` logs frame diagnostics. Add `-PwithSodium` or `-PwithIris`.
- `./gradlew.bat runClient -PwithIris -Pprofile -Ptrial=Test01 "-PcouchJar=../Couchcraft/build/libs/couchcraft-0.8.0-beta.1.jar"` runs the sibling's compiled performance suite using its dev classes and resources, a fresh world and virtual controllers at 3840 × 2160. Use a new trial name each time. Requires its matching build. Put the shader pack and Iris settings in Cadencia's ignored `run/automated/shaderpacks` and `config`. Check Vulkan, VSync off and the effective distance in the server log. The first three trials target 16 chunks.
- `./gradlew.bat verifyTrial -Pprofile` checks all three results and both view markers. `-PdisableReuse` on runClient disables both reuse paths.
- Results in `run/automated/logs/latest.log`, captures in `run/automated/couchcraft-dev`. Save those before the next run. Do not compare concurrent runs.
