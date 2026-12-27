package me.whereareiam.socialismus.module.dialogue.common.store;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import me.whereareiam.socialismus.module.dialogue.api.store.DialogueStores;
import org.jetbrains.annotations.NotNull;

/**
 * Dialogue's data in Socialismus's stores: in this server's memory, shared with the other servers by SocialismusNetwork
 * and kept across restarts by SocialismusDatabase.
 */
@Getter
@Singleton
@Accessors(fluent = true)
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SharedStores implements DialogueStores {
	private final @NotNull StoredConversations conversations;
	private final @NotNull StoredWaiting waiting;
	private final @NotNull StoredIgnores ignores;
	private final @NotNull StoredPreferences preferences;
	private final @NotNull StoredParticipants participants;
}
