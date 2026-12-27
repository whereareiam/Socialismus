package me.whereareiam.socialismus.module.dialogue.common.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.dialogue.api.model.DialoguePreferences;
import me.whereareiam.socialismus.module.dialogue.api.store.PreferencesStore;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.UnaryOperator;

/**
 * What players decided about their private messages; one who decided nothing has no entry.
 */
@Singleton
public class StoredPreferences implements PreferencesStore {
	static final StoreKey<UUID, DialoguePreferences> STORE = StoreKey.of("dialogue:preferences", UUID.class, DialoguePreferences.class)
			.replicated()
			.persistent();

	private final Store<UUID, DialoguePreferences> store;

	@Inject
	public StoredPreferences(@NotNull Stores stores) {
		store = stores.of(STORE);
	}

	@Override
	public @NotNull DialoguePreferences get(@NotNull UUID player) {
		return store.get(player).orElse(DialoguePreferences.NONE);
	}

	@Override
	public synchronized @NotNull DialoguePreferences update(@NotNull UUID player, @NotNull UnaryOperator<DialoguePreferences> change) {
		DialoguePreferences changed = change.apply(get(player));
		if (changed.equals(DialoguePreferences.NONE)) store.remove(player);
		else store.put(player, changed);

		return changed;
	}
}
