# Cadencia

Independent client mod for Minecraft 26.4.1. Read `.claude/rules/`, [status](docs/ESTADO.md), [plan](docs/PLAN.md) and [porting](docs/PORTING-26.4.1.md).
Keep Couchcraft and Radiante independent. No changes to their sources, profiles, saves or Prism.

## Commands (Windows, JDK 25)

- `./gradlew.bat build` runs unit tests, real mixin application, compatTest and Checkstyle.
- `./gradlew.bat build "-PcouchJar=../Couchcraft/build/libs/couchcraft-0.8.1-beta.1.jar"` includes Couchcraft in compatTest.
- `./gradlew.bat runClient -Pprofile` logs frame diagnostics. Add `-PwithSodium` or `-PwithIris`. It also writes Java's pauses to `run/automated/gc.log`. `-Pjvm="-XX:+UseCompactObjectHeaders"` adds options of Java to compare them.
- `./gradlew.bat runClient -PwithIris -Pprofile -Ptrial=Test01 "-PcouchJar=../Couchcraft/build/libs/couchcraft-0.8.1-beta.1.jar"` runs the sibling's compiled performance suite using its dev classes and resources, a fresh world and virtual controllers at 3840 × 2160. Use a new trial name each time. Requires its matching build. Put the shader pack and Iris settings in Cadencia's ignored `run/automated/shaderpacks` and `config`. Check Vulkan, VSync off and the effective distance in the server log. The first three trials target 16 chunks.
- Add `-Pscenes` to a new trial to use Cadencia’s ten extra scenes instead. The optional source in `src/dev/scenes` supplies PerformanceSuite to the local harness. Add `-PgeometryScene` to select the short glass and cloud trial instead of the ten scenes. Only the test copy in `build/harness/` excludes Couchcraft’s normal PerformanceSuite. Never modify the sibling jar or run either suite on a real save.
- Add `-PmainMods` to play with a copy of the mods, packs and settings of `../Couchcraft/run/iris`, in `run/main`. It copies them again each time and never writes there.
- `-Pscenes -PitemScenes=home` plays a house and a ranch, to measure items. `-Pscenes -PitemScenes=gallery` hangs the same items at eight distances with time stopped, and photographs them as always and with simpler sides, twice by turns, without shaders and with them. Compare those pictures pixel by pixel. `-PitemScenes=alone` is the gallery for one player, also without `-PwithIris`. `-PfullItems` turns the simpler sides off.
- `./gradlew.bat verifyTrial -Pprofile` checks the three benchmark results and both view markers. For either suite use `runClient verifyTrial` in the same invocation to check the selected scenes. `-PdisableReuse` on runClient disables both reuse paths. `-Pworkers=0` to `-Pworkers=6` selects the shared worker count. Use `-Pparticles` and `-Pitems` separately to test optional geometry jobs. Check GEOMETRY counters with profiling enabled.
- Results in `run/automated/logs/latest.log`, captures in `run/automated/couchcraft-dev`. Save those before the next run. Do not compare concurrent runs.

For a geometry trial use `./gradlew.bat runClient verifyTrial -PwithIris -Pprofile -Pscenes -PgeometryScene -Pparticles -Pitems -Ptrial=Geometry01 "-PcouchJar=../Couchcraft/build/libs/couchcraft-0.8.1-beta.1.jar"`. With profiling and a nonzero worker count, the verifier expects a used batch for each requested experiment. Turn improved transparency off in the isolated test client for the item case. OIT skips the distance sort.
