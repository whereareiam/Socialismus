package me.whereareiam.socialismus.module.dialogue.common;

import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.conditia.result.Reason;
import me.whereareiam.conditia.testing.TestSettings;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.model.config.MessagingFormats;
import me.whereareiam.socialismus.module.dialogue.api.model.config.ModerationFormats;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.style.Styles;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Dialogue's conditions bound for tests with a {@code permission} type like Socialismus's, so a test grants a mock
 * player a permission instead of stubbing a condition.
 */
public final class TestDialogueConditions {
	private TestDialogueConditions() {
	}

	public static DialogueConditions bound(DialogueSettings settings) {
		return bound(settings, new TestStyles());
	}

	public static DialogueConditions bound(DialogueSettings settings, Styles styles) {
		return bound(styles, () -> settings, MessagingFormats::new, ModerationFormats::new);
	}

	public static DialogueConditions bound(
			Supplier<DialogueSettings> settings,
			Supplier<MessagingFormats> formats,
			Supplier<ModerationFormats> moderation
	) {
		return bound(new TestStyles(), settings, formats, moderation);
	}

	private static DialogueConditions bound(
			Styles styles,
			Supplier<DialogueSettings> settings,
			Supplier<MessagingFormats> formats,
			Supplier<ModerationFormats> moderation
	) {
		DialogueConditions dialogueConditions = new DialogueConditions(conditions(), texts(), styles, settings::get, formats::get, moderation::get);
		dialogueConditions.bind();

		return dialogueConditions;
	}

	/**
	 * Dialogue's texts and Socialismus's, as the conditions word them.
	 */
	static ConditionTexts texts() {
		return TestTexts.of(DialogueMessages.class).conditionTexts();
	}

	static Conditions conditions() {
		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new TestSettings().read(Permission.Settings.class, node -> new Permission.Settings(TestSettings.texts(node, "permissions"))))
				.build());
		conditions.register(new Permission());

		return conditions;
	}

	static final class Permission implements ConditionType.Single<SocialismusPlayer, Permission.Settings> {
		record Settings(List<String> permissions) {
		}

		record Missing() implements Reason {
		}

		public @NotNull String name() {
			return "permission";
		}

		public @NotNull Class<SocialismusPlayer> subject() {
			return SocialismusPlayer.class;
		}

		public @NotNull Class<Settings> settings() {
			return Settings.class;
		}

		public @NotNull Set<Class<? extends Reason>> reasons() {
			return Set.of(Missing.class);
		}

		public @NotNull Outcome holds(@NotNull SocialismusPlayer player, @NotNull Settings settings) {
			return settings.permissions().stream().allMatch(player::hasPermission) ? Outcome.pass() : Outcome.fail(new Missing());
		}
	}
}
