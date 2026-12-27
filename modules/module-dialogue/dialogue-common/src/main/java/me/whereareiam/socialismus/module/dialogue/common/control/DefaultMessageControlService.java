package me.whereareiam.socialismus.module.dialogue.common.control;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.MessageControlService;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.DialogueNotices;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.ProviderCalls;
import me.whereareiam.socialismus.module.dialogue.common.sending.Recipient;
import me.whereareiam.socialismus.module.dialogue.common.sending.Recipients;
import me.whereareiam.socialismus.module.dialogue.common.sending.SenderPrivileges;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

/**
 * Lets players turn their private messages off and ignore others.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultMessageControlService implements MessageControlService {
	private final Provider<DialogueSettings> settings;
	private final CurrentMessaging messaging;
	private final SenderPrivileges privileges;
	private final Recipients recipients;
	private final Participants participants;
	private final ProviderCalls calls;
	private final DialogueNotices notices;

	@Override
	public void toggleMessages(@NotNull SocialismusPlayer player) {
		if (!settings.get().getControl().getToggle().isEnabled()) {
			notices.toggleUnavailable(player);
			return;
		}

		boolean off = messaging.preferences().update(player.getUniqueId(), current -> current.withMessagesOff(!current.isMessagesOff()))
				.isMessagesOff();
		notices.messagesToggled(player, off);
	}

	@Override
	public void ignore(@NotNull SocialismusPlayer player, @NotNull String targetName) {
		if (!settings.get().getControl().getIgnore().isEnabled()) {
			notices.ignoreUnavailable(player);
			return;
		}

		Optional<Participant> ignored = ignored(player).stream()
				.filter(other -> other.getName().equalsIgnoreCase(targetName))
				.findFirst();
		if (ignored.isPresent()) {
			messaging.ignores().unignore(player.getUniqueId(), ignored.get().getUniqueId());
			notices.ignoreChanged(player, ignored.get().getName(), false);
			return;
		}

		calls.ask(player, () -> recipients.find(player, targetName), found -> found.ifPresentOrElse(
				target -> ignore(player, target),
				() -> notices.noRecipient(player, targetName)
		));
	}

	@Override
	public void showIgnored(@NotNull SocialismusPlayer player) {
		notices.ignored(player, ignored(player));
	}

	private void ignore(SocialismusPlayer player, Recipient target) {
		if (target.getParticipant().is(player.getUniqueId())) {
			notices.samePlayer(player);
			return;
		}
		// The messages of someone who is away carry whether they are exempt themselves.
		if (target.getPlayer() != null && privileges.exemptFromIgnore(target.getPlayer())) {
			notices.ignoreExempt(player, target.getName());
			return;
		}

		messaging.ignores().ignore(player.getUniqueId(), target.getParticipant());
		notices.ignoreChanged(player, target.getName(), true);
	}

	private List<Participant> ignored(SocialismusPlayer player) {
		return messaging.ignores().ignored(player.getUniqueId()).stream().map(participants::named).toList();
	}
}
