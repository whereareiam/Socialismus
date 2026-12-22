package me.whereareiam.socialismus.common.condition;

import com.google.inject.Singleton;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The permissions the conditions in Socialismus's and its modules' files name, noted as they are read, for a platform
 * that has to know a permission before it can be asked for it.
 */
@Singleton
public final class NamedPermissions {
	private final Set<String> names = ConcurrentHashMap.newKeySet();

	/**
	 * Returns the permissions named so far.
	 *
	 * @return a copy of their names
	 */
	public @NotNull Set<String> names() {
		return Set.copyOf(names);
	}

	void add(@NotNull Collection<String> permissions) {
		names.addAll(permissions);
	}
}
