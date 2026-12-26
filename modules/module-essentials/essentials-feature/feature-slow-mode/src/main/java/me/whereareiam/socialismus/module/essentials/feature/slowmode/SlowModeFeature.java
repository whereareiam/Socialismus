package me.whereareiam.socialismus.module.essentials.feature.slowmode;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.common.feature.Refusals;
import me.whereareiam.socialismus.module.essentials.feature.slowmode.config.SlowModeSettings;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Lets staff slow a chat down, so each player waits between two messages there.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class SlowModeFeature implements Feature, WritingHandler {
	/**
	 * The feature's id.
	 */
	public static final String ID = "slow-mode";

	private final Provider<SlowModeSettings> settings;
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Writings writings;
	private final SlowChats chats;
	private final SlowModeCommand command;
	private volatile @Nullable SlowModeLists lists;

	@Override
	public @NotNull String getId() {
		return ID;
	}

	@Override
	public boolean isEnabled() {
		return settings.get().isEnabled();
	}

	@Override
	public void start() {
		reload();
		writings.add(this);
	}

	@Override
	public void reload() {
		SlowModeLists previous = lists;
		lists = new SlowModeLists(conditions, texts, settings.get());
		if (previous != null) previous.close();
	}

	@Override
	public void stop() {
		writings.remove(this);
		SlowModeLists previous = lists;
		lists = null;
		if (previous != null) previous.close();
	}

	@Override
	public @NotNull List<Object> commands() {
		return List.of(command);
	}

	@Override
	public @NotNull WritingStep step() {
		return WritingStep.ADMIT;
	}

	/**
	 * Runs after the features that refuse for longer, so a player hears of the lock before the wait.
	 */
	@Override
	public int order() {
		return 10;
	}

	@Override
	public void handle(@NotNull Writing writing) {
		SlowModeLists current = lists;
		if (current == null || writing.in(ChatMessage.PLACE).isEmpty()) return;

		writing.channel().ifPresent(chat -> chats.of(chat)
				.filter(duration -> !current.spares(writing.sender()))
				.ifPresent(duration -> Refusals.apply(
						writing,
						current.check(chat, duration, writing.sender()),
						texts,
						"essentials.slow-mode"
				)));
	}
}
