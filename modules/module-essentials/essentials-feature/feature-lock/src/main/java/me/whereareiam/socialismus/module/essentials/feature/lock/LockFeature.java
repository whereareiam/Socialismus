package me.whereareiam.socialismus.module.essentials.feature.lock;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.common.feature.SenderList;
import me.whereareiam.socialismus.module.essentials.feature.lock.config.LockSettings;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Lets staff lock a chat, so nobody writes in it but those its {@code bypass} spares.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class LockFeature implements Feature, WritingHandler {
	/**
	 * The feature's id.
	 */
	public static final String ID = "lock";

	private final Provider<LockSettings> settings;
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Writings writings;
	private final ChatLocks locks;
	private final LockMessages messages;
	private final LockCommands commands;
	private volatile @Nullable SenderList bypass;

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
		SenderList previous = bypass;
		bypass = SenderList.bind(conditions, texts, "lock.bypass", settings.get().getBypass());
		if (previous != null) previous.close();
	}

	@Override
	public void stop() {
		writings.remove(this);
		SenderList previous = bypass;
		bypass = null;
		if (previous != null) previous.close();
	}

	@Override
	public @NotNull List<Object> commands() {
		return List.of(commands);
	}

	@Override
	public @NotNull WritingStep step() {
		return WritingStep.ADMIT;
	}

	@Override
	public void handle(@NotNull Writing writing) {
		SenderList spared = bypass;
		if (spared == null || writing.in(ChatMessage.PLACE).isEmpty()) return;

		writing.channel()
				.filter(locks::isLocked)
				.filter(chat -> !spared.spares(writing.sender()))
				.ifPresent(chat -> writing.refuse(messages.refused(chat)));
	}
}
