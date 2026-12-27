package me.whereareiam.socialismus.module.chatter.common;

import com.google.inject.Provider;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.conditia.adapter.configura.ConfiguraSettings;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.conditia.model.Requirements;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.type.Format;
import me.whereareiam.keystone.common.configura.KeystoneModule;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Content;
import me.whereareiam.socialismus.common.condition.type.message.ContentCondition;
import me.whereareiam.socialismus.common.condition.type.recording.CooldownCondition;
import me.whereareiam.socialismus.common.condition.type.recording.Cooldowns;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.config.SocialismusConfiguraModule;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.InternalChat;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.api.source.AnswerSources;
import me.whereareiam.socialismus.module.chatter.api.text.ChatterMessages;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import net.kyori.adventure.text.Component;

import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * What Chatter's tests share: players whose chat is kept, rules written as in a file, and Socialismus's real texts and
 * conditions.
 */
public final class TestChatter {
	public static final Configura CONFIGURA = Config.builder()
			.format(Format.YAML)
			.module(new SocialismusConfiguraModule())
			.module(new KeystoneModule())
			.feature(new ConditiaFeature())
			.build();

	private TestChatter() {
	}

	public static void logging() {
		Logger.init(mock(LoggingHelper.class));
	}

	public static TestTexts texts() {
		return TestTexts.of(ChatterMessages.class);
	}

	public static SocialismusPlayer player(TestTexts texts, String name) {
		SocialismusPlayer player = texts.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
		when(player.getUsername()).thenReturn(name);
		when(player.isHostedHere()).thenReturn(true);
		when(player.getAudience()).thenReturn(new RecordingAudience());

		return player;
	}

	public static List<String> shown(SocialismusPlayer player) {
		return ((RecordingAudience) player.getAudience()).shown();
	}

	public static Conditions conditions() {
		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new ConfiguraSettings(CONFIGURA.mapper()))
				.wordings(Arrays.stream(ConditionTexts.Word.values()).map(ConditionTexts.Word::wording).toList())
				.build());
		conditions.register(new ContentCondition());
		conditions.register(new CooldownCondition(new Cooldowns(new DefaultStores(new SerializationServiceAdapter()), Clock.systemUTC())));

		return conditions;
	}

	/**
	 * A rule for messages with the given words that answers with a text.
	 */
	public static AnswerRule.AnswerRuleBuilder rule(String id, String words, String answer) {
		return AnswerRule.builder().id(id).requires(requires("- content: { words: \"" + words + "\" }")).display(says(answer));
	}

	public static Display says(String answer) {
		return Display.chat(Content.of(answer));
	}

	/**
	 * A list as an admin writes it.
	 */
	public static Requirements requires(String yaml) {
		try {
			return CONFIGURA.mapper().readValue(yaml, Requirements.class);
		} catch (java.io.IOException failure) {
			throw new java.io.UncheckedIOException(failure);
		}
	}

	/**
	 * Chatter's rules, bound.
	 */
	public static ChatterRules rules(TestTexts texts, AnswerSources sources, AnswerRule... rules) {
		ChatterRules bound = new ChatterRules(conditions(), texts.conditionTexts(), sources, () -> List.of(rules));
		bound.bind();

		return bound;
	}

	/**
	 * Chatter's rules, read from elsewhere, such as from files.
	 */
	public static ChatterRules rulesFrom(Provider<List<AnswerRule>> source) {
		return new ChatterRules(conditions(), texts().conditionTexts(), mock(AnswerSources.class), source);
	}

	public static ChatMessage message(SocialismusPlayer sender, String text) {
		return ChatMessage.builder()
				.id(1)
				.sender(sender)
				.recipients(List.of(sender))
				.content(Component.text(text))
				.chat(InternalChat.builder().id("global").build())
				.build();
	}
}
