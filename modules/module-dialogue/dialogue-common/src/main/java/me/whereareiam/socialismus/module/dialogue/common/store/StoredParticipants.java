package me.whereareiam.socialismus.module.dialogue.common.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.store.ParticipantStore;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.StoreKey;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Everyone who joined: their name by unique id, and who a name belongs to. A name is only trusted while its owner still
 * has it, so a renamed player is not found under the name they gave up.
 */
@Singleton
public class StoredParticipants implements ParticipantStore {
	static final StoreKey<UUID, String> NAMES = StoreKey.of("dialogue:names", UUID.class, String.class)
			.replicated()
			.persistent();
	static final StoreKey<String, UUID> OWNERS = StoreKey.of("dialogue:name-owners", String.class, UUID.class)
			.replicated()
			.persistent();

	private final Store<UUID, String> names;
	private final Store<String, UUID> owners;

	@Inject
	public StoredParticipants(@NotNull Stores stores) {
		names = stores.of(NAMES);
		owners = stores.of(OWNERS);
	}

	@Override
	public void remember(@NotNull Participant participant) {
		UUID uniqueId = participant.getUniqueId();
		String name = participant.getName();
		if (!names.get(uniqueId).filter(name::equals).isPresent()) names.put(uniqueId, name);
		if (!owners.get(key(name)).filter(uniqueId::equals).isPresent()) owners.put(key(name), uniqueId);
	}

	@Override
	public @NotNull Optional<Participant> find(@NotNull UUID uniqueId) {
		return names.get(uniqueId).map(name -> new Participant(uniqueId, name));
	}

	@Override
	public @NotNull Optional<Participant> find(@NotNull String name) {
		return owners.get(key(name))
				.flatMap(this::find)
				.filter(participant -> participant.getName().equalsIgnoreCase(name));
	}

	private static String key(String name) {
		return name.toLowerCase(Locale.ROOT);
	}
}
