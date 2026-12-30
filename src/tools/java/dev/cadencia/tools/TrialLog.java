package dev.cadencia.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** A game can exit successfully without finishing all measurements. */
public final class TrialLog {
	private TrialLog() {
	}

	public static void main(final String[] args) throws IOException {
		String log = Files.readString(Path.of(args[0]));
		List<String> scenes = switch (args[2]) {
			case "scenes" -> List.of("empty", "farm", "village", "storage", "forest", "rain", "combat", "explosions", "warm-creatures", "dimensions");
			case "geometry" -> List.of("glass", "particles");
			case "home" -> List.of("house", "ranch");
			case "gallery", "alone" -> List.of();
			default -> List.of("creatures", "flying-together", "flying-apart");
		};
		for (String scene : scenes) {
			require(log, "PERF 2p-" + scene + " players=2");
		}

		require(log, "Script complete:");
		require(log, ", 0 failed []");
		if (Boolean.parseBoolean(args[1])) {
			require(log, "[Cadencia] STAGES view=1 ");
			require(log, "[Cadencia] STAGES view=2 ");
			require(log, "[Cadencia] JOBS workers=");
		}

		for (int i = 3; i < args.length; i++) {
			String marker = "[Cadencia] GEOMETRY kind=" + args[i] + " ";
			if (log.lines().noneMatch(line -> line.contains(marker) && line.matches(".* used=[1-9][0-9]* .*"))) {
				throw new IllegalStateException("No worker result consumed for " + args[i]);
			}
		}

		log.lines().filter(line -> line.contains(" PERF 2p-")).forEach(System.out::println);
	}

	private static void require(final String log, final String marker) {
		if (!log.contains(marker)) {
			throw new IllegalStateException("Missing " + marker);
		}
	}
}
