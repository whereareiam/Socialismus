package me.whereareiam.socialismus.config;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.configura.Configura;
import me.whereareiam.socialismus.logging.Logger;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * A folder of config files that each hold a list, such as {@code tags/}: every file is read as it is written, and an
 * empty folder first gets the default files.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigFolder {
	/**
	 * Reads every file of a folder; one that cannot be read is logged and left out.
	 *
	 * @param configura reads and writes the files
	 * @param folder    the folder
	 * @param type      the model of a file
	 * @param defaults  the default files by name, written when the folder holds none
	 * @param <C>       the model of a file
	 * @return the files, in the order of their names
	 */
	public static <C> @NotNull List<C> read(
			@NotNull Configura configura,
			@NotNull Path folder,
			@NotNull Class<C> type,
			@NotNull Supplier<Map<String, C>> defaults
	) {
		try {
			Files.createDirectories(folder);
			if (names(folder).isEmpty()) defaults.get().forEach((name, file) -> configura.write(folder.resolve(name), file));

			List<C> files = new ArrayList<>();
			for (String name : names(folder)) {
				try {
					files.add(configura.read(folder.resolve(name), type));
				} catch (RuntimeException failure) {
					Logger.severe(failure, "Could not read %s/%s", folder, name);
				}
			}

			return files;
		} catch (IOException failure) {
			Logger.severe(failure, "Could not read the folder %s", folder);
			return List.of();
		}
	}

	/**
	 * Adds a file to a folder, unless it holds one of that name.
	 *
	 * @param configura writes the file
	 * @param folder    the folder
	 * @param name      the file's name without its ending
	 * @param file      the file
	 * @return whether it was written
	 * @throws UncheckedIOException when the folder cannot be read or made
	 */
	public static boolean add(@NotNull Configura configura, @NotNull Path folder, @NotNull String name, @NotNull Object file) {
		try {
			Files.createDirectories(folder);
			if (names(folder).contains(name)) return false;
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not read the folder " + folder, failure);
		}

		configura.write(folder.resolve(name), file);
		return true;
	}

	private static List<String> names(Path folder) throws IOException {
		try (Stream<Path> paths = Files.list(folder)) {
			return paths.filter(Files::isRegularFile)
					.map(path -> path.getFileName().toString())
					.filter(name -> !name.startsWith("."))
					.map(name -> name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name)
					.filter(name -> !name.isEmpty())
					.distinct()
					.sorted()
					.toList();
		}
	}
}
