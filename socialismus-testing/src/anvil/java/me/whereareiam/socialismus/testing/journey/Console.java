package me.whereareiam.socialismus.testing.journey;

import me.whereareiam.anvil.api.process.ConsoleWatch;
import me.whereareiam.anvil.api.process.ProcessConsole;
import me.whereareiam.anvil.api.scenario.ScenarioContext;
import me.whereareiam.socialismus.testing.environment.Network;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.regex.Pattern;

/**
 * The console of a process of the network, by default the one that runs Socialismus: runs commands as the console and reads what the process
 * printed. Output printed after a command is watched from the moment it is sent; output from before the test,
 * such as the startup banner, is read from the process's log.
 */
public final class Console {
	private static final Duration TIMEOUT = Duration.ofSeconds(15);
	private static final Pattern ANSI_CODE = Pattern.compile("\u001B\\[[;\\d]*m");

	private final ScenarioContext anvil;
	private final String process;
	private final ProcessConsole console;

	private Console(ScenarioContext anvil, String process, ProcessConsole console) {
		this.anvil = anvil;
		this.process = process;
		this.console = console;
	}

	/**
	 * Returns the console of the process that runs Socialismus; on a network where several do, the first of them.
	 */
	@NotNull
	public static Console of(@NotNull ScenarioContext anvil) {
		return of(anvil, Network.of(anvil).process());
	}

	/**
	 * Returns the console of a process of the network.
	 *
	 * @param anvil   the running network
	 * @param process the process, such as {@link Network#LOBBY}
	 */
	@NotNull
	public static Console of(@NotNull ScenarioContext anvil, @NotNull String process) {
		return new Console(anvil, process, anvil.processes().get(process).console());
	}

	/**
	 * Watches what the process prints from now on, such as a line another process's action causes.
	 *
	 * @return what the process prints from now on
	 */
	@NotNull
	public Output watch() {
		ConsoleWatch output = console.watch();
		return text -> printed(output, text);
	}

	/**
	 * Runs a command as the console.
	 *
	 * @return what the process prints from now on
	 */
	@NotNull
	public Output run(@NotNull String command) {
		ConsoleWatch output = console.watch();
		console.sendCommand(command);

		return text -> printed(output, text);
	}

	/**
	 * Returns what the process printed since it started, from its log, without colour codes, which Spigot keeps in
	 * its log and Paper and Velocity leave out.
	 */
	@NotNull
	public String log() {
		try {
			return plain(anvil.processes().get(process).files().read("logs/latest.log"));
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not read the log of " + process, failure);
		}
	}

	/**
	 * Waits for a line that reads as the text: a coloured word puts its codes in the middle of the line.
	 */
	private static String printed(ConsoleWatch output, String text) {
		return plain(output.printed(line -> plain(line).contains(text), TIMEOUT));
	}

	private static String plain(String output) {
		return ANSI_CODE.matcher(output).replaceAll("");
	}

	/**
	 * What a process prints after a command.
	 */
	@FunctionalInterface
	public interface Output {
		/**
		 * Expects a line that contains the given text, whatever its colours.
		 *
		 * @return the line, without colour codes
		 */
		@NotNull
		String printed(@NotNull String text);
	}
}
