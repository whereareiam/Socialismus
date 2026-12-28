package me.whereareiam.socialismus.common.text;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import org.jetbrains.annotations.NotNull;

/**
 * Opens the texts of Socialismus once the data directory is migrated, and stops watching the language files when
 * Socialismus stops.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class TextLifecycle implements RuntimeLifecycle {
	private final DefaultTextService texts;

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.TEXTS;
	}

	@Override
	public void initialize() {
		texts.open();
	}

	@Override
	public void shutdown() {
		texts.close();
	}
}
