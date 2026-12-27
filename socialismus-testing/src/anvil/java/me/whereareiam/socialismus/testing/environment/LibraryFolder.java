package me.whereareiam.socialismus.testing.environment;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.anvil.api.process.ProcessFiles;
import me.whereareiam.anvil.api.scenario.ScenarioAccess;
import me.whereareiam.anvil.api.workspace.model.AssetSource;
import me.whereareiam.anvil.api.workspace.model.WorkspaceAsset;
import me.whereareiam.anvil.api.workspace.model.WorkspaceCache;
import me.whereareiam.anvil.api.workspace.model.WorkspacePlan;
import me.whereareiam.anvil.api.workspace.type.AssetInstallMode;
import me.whereareiam.anvil.api.workspace.type.CacheIdentity;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The libraries every server of a journey starts with, which the build collected from Attache's descriptors, so that no
 * server downloads one. A library the build does not know of fails the network that needs it: on GitHub each job would
 * ask Maven Central for it.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class LibraryFolder {
	private static final String ARTIFACT = "libraries";
	/** Where Attache's launcher keeps the plugin a jar carries, which it unpacks rather than downloads. */
	private static final String PLUGIN = "attache/plugin/";

	/**
	 * Fills a folder Attache keeps libraries in. The folder is kept for the next network with the same server, together
	 * with the copies Attache relocated or downgraded, until the build collects other libraries.
	 *
	 * @param workspace the workspace of the process
	 * @param folder    the folder, relative to the workspace
	 */
	static void fill(@NotNull WorkspacePlan.WorkspacePlanBuilder workspace, @NotNull String folder) {
		workspace.asset(WorkspaceAsset.builder()
						.group("libraries")
						.source(AssetSource.artifact(ARTIFACT))
						.target(Path.of(folder))
						.mode(AssetInstallMode.SEED_ONCE)
						.build())
				.cache(WorkspaceCache.builder()
						.group("libraries")
						.path(Path.of(folder))
						.key(folder + ":" + String.join(",", new TreeSet<>(collected())))
						.identity(CacheIdentity.PROCESS)
						.build());
	}

	/**
	 * Fails when a process that has started keeps a library in one of its folders that it did not start with.
	 *
	 * @param anvil   the running network
	 * @param process the process that runs Socialismus
	 * @param folders the folders filled with {@link #fill}
	 */
	static void requireNoDownload(@NotNull ScenarioAccess anvil, @NotNull String process, @NotNull List<String> folders)
			throws IOException {
		Set<String> collected = collected();
		ProcessFiles files = anvil.processes().get(process).files();
		Set<String> downloaded = new TreeSet<>();
		for (String folder : folders)
			downloaded.addAll(libraries(files, folder, ""));
		downloaded.removeIf(library -> collected.contains(library) || library.startsWith(PLUGIN));

		if (!downloaded.isEmpty())
			throw new AssertionError("The process " + process + " downloaded libraries the build did not collect; declare them "
					+ "with Attache's Gradle plugin: " + downloaded);
	}

	/**
	 * Returns the libraries the build collected, each as its folder in the Maven layout, such as
	 * {@code com/zaxxer/HikariCP/7.1.0}.
	 */
	private static Set<String> collected() {
		Path folder = Path.of(System.getProperty("anvil.artifact." + ARTIFACT));
		try (Stream<Path> files = Files.walk(folder)) {
			return files.filter(Files::isRegularFile)
					.map(file -> folder.relativize(file.getParent()).toString().replace('\\', '/'))
					.collect(Collectors.toSet());
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not list the collected libraries in " + folder, failure);
		}
	}

	/**
	 * Returns the libraries a process keeps, as {@link #collected()} names them. The copies Attache makes of a library,
	 * such as a relocated one, lie in the library's folder.
	 */
	private static Set<String> libraries(ProcessFiles files, String folder, String path) throws IOException {
		Set<String> libraries = new HashSet<>();
		for (String name : files.list(folder + "/" + path)) {
			if (name.contains(".jar")) libraries.add(path);
			else libraries.addAll(libraries(files, folder, path.isEmpty() ? name : path + "/" + name));
		}

		return libraries;
	}
}
