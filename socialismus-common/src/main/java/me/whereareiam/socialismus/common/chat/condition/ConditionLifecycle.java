package me.whereareiam.socialismus.common.chat.condition;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.common.chat.spy.ChatSubject;
import me.whereareiam.socialismus.common.condition.DefaultConditionTexts;
import me.whereareiam.socialismus.lifecycle.RuntimeLifecycle;
import me.whereareiam.socialismus.lifecycle.StartupPhase;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;

/**
 * Binds the conditions of the chats and the chat settings once the modules have registered their condition types,
 * so a chat's list may name one. A list that cannot be bound stops the startup with its path. Before, it tells the
 * admin which reasons no phrase words.
 */
@RequiredArgsConstructor(onConstructor_ = {@Inject})
public final class ConditionLifecycle implements RuntimeLifecycle {
	private final DefaultChatConditions chats;
	private final ChatSettingsConditions settings;
	private final DefaultConditionTexts texts;
	private final Conditions conditions;
	private final Spying spying;
	private final ChatSubject chatSubject;

	@Override
	public @NotNull StartupPhase phase() {
		return StartupPhase.CONDITIONS;
	}

	@Override
	public void initialize() {
		texts.checkReasons(conditions);
		settings.start();
		chats.start();
		spying.add(chatSubject);
	}

	@Override
	public void shutdown() {
		spying.remove(chatSubject.id());
		chats.stop();
		settings.stop();
	}
}
