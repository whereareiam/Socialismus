package me.whereareiam.socialismus.module.dialogue.common.sending;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Judges whether a player may write to someone: {@code messaging.requires} for the sender, then
 * {@code messaging.reaches} for the recipient, worded for the participant the failed condition was about through
 * Dialogue's texts.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class MessagingConditions {
	private final DialogueConditions conditions;
	private final ConditionTexts conditionTexts;

	/**
	 * Judges whether the sender may write to the recipient. Whether one who is away may receive it is checked once they
	 * read it. A refusal carries why, worded by the line's {@code denied} or by the {@code dialogue.denied.*} text of its
	 * reason, under {@code sender} or {@code recipient} for the participant the failed condition was about.
	 *
	 * @param sender    the player who writes
	 * @param recipient whom they write to
	 * @return whether the message may be sent, and why not
	 */
	public @NotNull Judgement judge(@NotNull SocialismusPlayer sender, @NotNull Recipient recipient) {
		Verdict verdict = recipient.isAway() ? conditions.writes(sender) : conditions.writes(sender, recipient.getPlayer());
		if (verdict instanceof Verdict.Passed passed) return new Judgement(true, null, passed);
		if (!(verdict instanceof Verdict.Failed failed)) return Judgement.REFUSED;

		Display reason = conditionTexts.denied(failed, "dialogue", Map.of("recipientName", recipient.getName()))
				.orElse(null);

		return new Judgement(false, reason, null);
	}

	/**
	 * Whether a private message may be sent, and when not, why.
	 *
	 * @param allowed whether the message may be sent
	 * @param reason  why it may not, as the sender is told; {@code null} when allowed or nothing words it
	 * @param passed  what is recorded once the message is sent, such as a cooldown; {@code null} when refused
	 */
	public record Judgement(
			boolean allowed,
			@Nullable Display reason,
			@Nullable Verdict.Passed passed
	) {
		static final Judgement ALLOWED = new Judgement(true, null, null);
		static final Judgement REFUSED = new Judgement(false, null, null);
	}
}
