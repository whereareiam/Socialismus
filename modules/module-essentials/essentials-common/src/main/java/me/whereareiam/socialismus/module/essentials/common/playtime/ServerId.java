package me.whereareiam.socialismus.module.essentials.common.playtime;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

/**
 * Tells this server's share of the playtime from those of others, by an id written once into the module's folder. A
 * server's name would not do: renaming the server would count its players' time twice.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ServerId {
	private static final String FILE = "server-id.txt";

	/**
	 * Reads this server's id, and makes one on the first start.
	 *
	 * @param folder the module's folder
	 * @return the id
	 */
	public static @NotNull String of(@NotNull Path folder) {
		Path file = folder.resolve(FILE);
		try {
			String known = Files.exists(file) ? Files.readString(file).trim() : "";
			if (!known.isEmpty()) return known;

			String id = UUID.randomUUID().toString();
			Files.createDirectories(folder);
			Files.writeString(file, id + System.lineSeparator());

			return id;
		} catch (IOException failure) {
			throw new UncheckedIOException("Could not read or write " + file, failure);
		}
	}
}
