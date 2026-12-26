package me.whereareiam.socialismus.module.colorizer.testing;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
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
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.condition.ConditionLists;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.colorizer.api.model.Palette;
import me.whereareiam.socialismus.module.colorizer.api.text.ColorizerMessages;
import me.whereareiam.socialismus.module.colorizer.common.palette.DefaultColorizerService;
import me.whereareiam.socialismus.module.colorizer.common.palette.PaletteChoices;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * What Colorizer's tests share: players with permissions, palettes, and the service over Socialismus's own stores,
 * conditions and texts.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TestColorizer {
	public static final TestTexts TEXTS = TestTexts.of(ColorizerMessages.class);

	public static void logging() {
		Logger.init(mock(LoggingHelper.class));
	}

	/**
	 * A player whose permissions a test changes through the set it hands in.
	 */
	public static @NotNull SocialismusPlayer player(@NotNull String name, @NotNull Set<String> permissions) {
		SocialismusPlayer player = TEXTS.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
		when(player.getUsername()).thenReturn(name);
		when(player.hasPermission(anyString())).thenAnswer(call -> permissions.contains(call.getArgument(0, String.class)));
		when(player.isHostedHere()).thenReturn(true);
		when(player.getAudience()).thenReturn(new RecordingAudience());

		return player;
	}

	public static @NotNull SocialismusPlayer player(@NotNull String name, @NotNull String... permissions) {
		return player(name, new CopyOnWriteArraySet<>(List.of(permissions)));
	}

	public static @NotNull RecordingAudience audience(@NotNull SocialismusPlayer player) {
		return (RecordingAudience) player.getAudience();
	}

	/**
	 * A palette everyone may use.
	 */
	public static @NotNull Palette palette(@NotNull String id, @NotNull String... colours) {
		return Palette.builder().id(id).colors(List.of(colours)).build();
	}

	/**
	 * A palette that needs a permission.
	 */
	public static @NotNull Palette locked(@NotNull String id, @NotNull String permission, @NotNull String... colours) {
		return Palette.builder().id(id).colors(List.of(colours)).requires(ConditionLists.permission(permission)).build();
	}

	/**
	 * The service with the given palettes on offer.
	 */
	public static @NotNull DefaultColorizerService service(@NotNull List<Palette> palettes) {
		DefaultColorizerService service = new DefaultColorizerService(
				conditions(),
				TEXTS.conditionTexts(),
				() -> palettes,
				new PaletteChoices(new DefaultStores(new SerializationServiceAdapter()))
		);
		service.bind();

		return service;
	}

	public static @NotNull Conditions conditions() {
		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new ConfiguraSettings(configura().mapper()))
				.wordings(Arrays.stream(ConditionTexts.Word.values()).map(ConditionTexts.Word::wording).toList())
				.build());
		conditions.register(new PermissionCondition());

		return conditions;
	}

	public static @NotNull Configura configura() {
		return Config.builder()
				.format(Format.YAML)
				.module(new SocialismusConfiguraModule())
				.feature(PostProcessFeature.defaults())
				.feature(PolymorphicFeature.defaults())
				.feature(new ConditiaFeature())
				.build();
	}

	/**
	 * The parts of a component as {@code text=colour}, such as {@code red=#ff5555}, following parts of one colour
	 * joined; a part without a colour ends in {@code =none}.
	 */
	public static @NotNull List<String> colours(@NotNull Component component) {
		List<String[]> parts = new ArrayList<>();
		collect(component, null, parts);

		return parts.stream().map(part -> part[0] + "=" + part[1]).toList();
	}

	private static void collect(Component node, TextColor inherited, List<String[]> parts) {
		TextColor colour = node.color() == null ? inherited : node.color();
		String shown = colour == null ? "none" : colour.asHexString().toLowerCase(Locale.ROOT);
		if (node instanceof TextComponent text && !text.content().isEmpty()) {
			if (!parts.isEmpty() && parts.getLast()[1].equals(shown)) parts.getLast()[0] += text.content();
			else parts.add(new String[]{text.content(), shown});
		}
		node.children().forEach(child -> collect(child, colour, parts));
	}
}
