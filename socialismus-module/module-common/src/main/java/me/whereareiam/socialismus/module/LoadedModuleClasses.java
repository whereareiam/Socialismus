package me.whereareiam.socialismus.module;

import com.google.inject.Singleton;
import org.jetbrains.annotations.NotNull;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Remembers each module's main class while the module is loaded; it never keeps a module that stopped in memory.
 */
@Singleton
public final class LoadedModuleClasses implements ModuleClasses {
	private final Map<String, WeakReference<Class<?>>> mains = new ConcurrentHashMap<>();

	void loaded(@NotNull String id, @NotNull Class<?> main) {
		mains.put(id, new WeakReference<>(main));
	}

	@Override
	public @NotNull Optional<Class<?>> main(@NotNull String id) {
		return Optional.ofNullable(mains.get(id)).map(WeakReference::get);
	}
}
