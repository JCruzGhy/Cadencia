# Testing

- `build` must pass before every commit. It runs `test`, `compatTest` and the rules of `code.md` that Checkstyle can check.
- A bug that can be reproduced without the game gets a test that fails before the fix.
- Apply all mixins with plain Minecraft and with Sodium and Iris. Use -PcouchJar to repeat with Couchcraft. Change dependency versions one at a time.
- Test names say what is expected. Test cancellation, ordering and concurrency with latches instead of sleeps.

## Scripts

- Play the performance trial from CLAUDE.md on Windows with virtual controllers, in a fresh world under run/automated. Never target a real profile or save.
- Review both halves of all captures, including the ten extra scenes for a profiling change. For a change in items also use their scenes from CLAUDE.md. Check the log for completion and per-view samples. Wait for a condition when loading can take longer.
- A change that saves less than a millisecond is not seen between two games. Measure it with `-PitemScenes=turns`, which turns it on and off in the same one, and at a size where the graphics card is not the limit.
- Compare one change at a time, never benchmark two games together. Keep the scene, pack, heap, render distance and resolution fixed.
- Two players first. Before release also test one and four, joining, leaving, dimensions, reloads and both graphics backends where supported.
- Report what was measured and what is pending in docs. A single pass cannot establish a speedup.
