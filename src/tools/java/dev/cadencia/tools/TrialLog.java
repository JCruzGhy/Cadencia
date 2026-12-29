package dev.cadencia.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** A game can exit successfully without finishing all three measurements. */
public final class TrialLog {
	private TrialLog() {
	}

	public static void main(final String[] args) throws IOException {
		String log = Files.readString(Path.of(args[0]));
		for (String scene : List.of("creatures", "flying-together", "flying-apart")) {
			require(log, "PERF 2p-" + scene + " players=2");
		}

		require(log, "Script complete:");
		require(log, ", 0 failed []");
		if (Boolean.parseBoolean(args[1])) {
			require(log, "[Cadencia] STAGES view=1 ");
			require(log, "[Cadencia] STAGES view=2 ");
		}

		log.lines().filter(line -> line.contains(" PERF 2p-")).forEach(System.out::println);
	}

	private static void require(final String log, final String marker) {
		if (!log.contains(marker)) {
			throw new IllegalStateException("Missing " + marker);
		}
	}
}
