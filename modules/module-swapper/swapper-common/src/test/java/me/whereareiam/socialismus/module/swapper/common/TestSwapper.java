package me.whereareiam.socialismus.module.swapper.common;

import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.adapter.configura.ConditiaFeature;
import me.whereareiam.conditia.adapter.configura.ConfiguraSettings;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.configura.Config;
import me.whereareiam.configura.Configura;
import me.whereareiam.configura.feature.polymorphic.PolymorphicFeature;
import me.whereareiam.configura.feature.postprocess.PostProcessFeature;
import me.whereareiam.configura.type.Format;
import me.whereareiam.socialismus.common.condition.type.PermissionCondition;
import me.whereareiam.socialismus.common.config.SocialismusConfiguraModule;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swap;
import me.whereareiam.socialismus.module.swapper.api.model.swapper.Swapper;
import me.whereareiam.socialismus.module.swapper.api.text.SwapperMessages;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperConditions;
import me.whereareiam.socialismus.module.swapper.common.condition.SwapperSet;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * What Swapper's tests share: players with permissions, Socialismus's conditions and Configura, and Swapper's texts.
 */
public final class TestSwapper {
	public static final TestTexts TEXTS = TestTexts.of(SwapperMessages.class);

	private TestSwapper() {
	}

	public static void logging() {
		Logger.init(mock(LoggingHelper.class));
	}

	public static SocialismusPlayer player(String name, String... permissions) {
		SocialismusPlayer player = TEXTS.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
		when(player.getUsername()).thenReturn(name);
		when(player.hasPermission(anyString())).thenAnswer(call -> Set.of(permissions).contains(call.getArgument(0, String.class)));
		when(player.getAudience()).thenReturn(new RecordingAudience());

		return player;
	}

	public static List<String> shown(SocialismusPlayer player) {
		return ((RecordingAudience) player.getAudience()).shown();
	}

	public static Swap swap(String content, String... written) {
		return Swap.builder().written(List.of(written)).content(List.of(content)).build();
	}

	public static Swap pattern(String content, String pattern) {
		return Swap.builder().pattern(pattern).content(List.of(content)).build();
	}

	public static Swapper swapper(String id, Swap... swaps) {
		return Swapper.builder().id(id).swaps(List.of(swaps)).build();
	}

	public static SwapperSet set(Swapper... swappers) {
		return SwapperSet.bind(conditions(), TEXTS.conditionTexts(), List.of(swappers));
	}

	public static SwapperConditions service(List<Swapper> swappers) {
		SwapperConditions service = new SwapperConditions(conditions(), TEXTS.conditionTexts(), () -> swappers);
		service.bind();

		return service;
	}

	public static Configura configura() {
		return Config.builder()
				.format(Format.YAML)
				.module(new SocialismusConfiguraModule())
				.feature(PostProcessFeature.defaults())
				.feature(PolymorphicFeature.defaults())
				.feature(new ConditiaFeature())
				.build();
	}

	private static Conditions conditions() {
		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new ConfiguraSettings(configura().mapper()))
				.build());
		conditions.register(new PermissionCondition());

		return conditions;
	}
}
