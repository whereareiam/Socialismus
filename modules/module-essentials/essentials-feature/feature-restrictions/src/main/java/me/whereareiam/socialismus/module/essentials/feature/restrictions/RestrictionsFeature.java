package me.whereareiam.socialismus.module.essentials.feature.restrictions;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.module.essentials.api.feature.Feature;
import me.whereareiam.socialismus.module.essentials.common.feature.Refusals;
import me.whereareiam.socialismus.module.essentials.common.feature.SenderList;
import me.whereareiam.socialismus.module.essentials.feature.restrictions.config.RestrictionsSettings;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.writing.Writing;
import me.whereareiam.socialismus.writing.WritingHandler;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.socialismus.writing.type.WritingStep;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Holds players to the rules of its file wherever they write, chats and private messages alike, such as a playtime
 * newcomers need first.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class RestrictionsFeature implements Feature, WritingHandler {
	/**
	 * The feature's id.
	 */
	public static final String ID = "restrictions";

	/**
	 * The place Dialogue names for private messages; Essentials runs without Dialogue, so it only knows the name.
	 */
	private static final String PRIVATE_MESSAGES = "dialogue:private";

	private final Provider<RestrictionsSettings> settings;
	private final Conditions conditions;
	private final ConditionTexts texts;
	private final Writings writings;
	private volatile List<Bound> rules = List.of();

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
		List<Bound> bound = new ArrayList<>();
		try {
			List<RestrictionsSettings.Rule> written = settings.get().getRules();
			for (int index = 0; index < written.size(); index++) {
				String path = "restrictions.rules[" + index + "].requires";
				bound.add(new Bound(written.get(index), SenderList.bind(conditions, texts, path, written.get(index).getRequires())));
			}
		} catch (RuntimeException failure) {
			close(bound);
			throw failure;
		}

		replace(List.copyOf(bound));
	}

	@Override
	public void stop() {
		writings.remove(this);
		replace(List.of());
	}

	@Override
	public @NotNull WritingStep step() {
		return WritingStep.ADMIT;
	}

	@Override
	public void handle(@NotNull Writing writing) {
		for (Bound bound : rules) {
			if (writing.isRefused()) return;
			if (covers(bound.rule(), writing)) Refusals.apply(writing, bound.requires().check(writing.sender()), texts, "essentials.restrictions");
		}
	}

	private static boolean covers(RestrictionsSettings.Rule rule, Writing writing) {
		if (writing.in(ChatMessage.PLACE).isPresent()) return writing.channel().filter(rule::covers).isPresent();

		return rule.isPrivateMessages() && writing.getPlace().getName().equals(PRIVATE_MESSAGES);
	}

	private void replace(List<Bound> next) {
		List<Bound> previous = rules;
		rules = next;
		close(previous);
	}

	private static void close(List<Bound> bound) {
		bound.forEach(each -> each.requires().close());
	}

	private record Bound(RestrictionsSettings.Rule rule, SenderList requires) {
	}
}
