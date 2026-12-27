package me.whereareiam.socialismus.module.roomster.common;

import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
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
import me.whereareiam.keystone.common.configura.KeystoneModule;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.common.chat.DefaultChatFocus;
import me.whereareiam.socialismus.common.condition.type.PermissionCondition;
import me.whereareiam.socialismus.common.config.SerializationServiceAdapter;
import me.whereareiam.socialismus.common.config.SocialismusConfiguraModule;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.model.Room;
import me.whereareiam.socialismus.module.roomster.api.text.RoomsterMessages;
import me.whereareiam.socialismus.module.roomster.api.type.RoomVisibility;
import me.whereareiam.socialismus.module.roomster.common.condition.MemberCondition;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.chat.ChatCoordinationService;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.container.ChatContainerService;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Roomster as a server runs it, with its default files in a folder of the test, Socialismus's stores, conditions and
 * texts, and players who record what they are told.
 */
public final class TestRoomster {
	private final Map<String, SocialismusPlayer> players = new LinkedHashMap<>();
	private final ChatContainerService chats = mock(ChatContainerService.class);
	private final ChatCoordinationService coordination = mock(ChatCoordinationService.class);
	private final EventManager events = mock(EventManager.class);
	private final Spying spying = mock(Spying.class);
	private final Writings writings = new DefaultWritings(new GeneratedChatMessages());
	private final PlayerRegistry registry = registry();
	private final DefaultChatFocus focus = new DefaultChatFocus(registry, events);
	private final TestTexts texts = TestTexts.of(RoomsterMessages.class);
	private final Injector injector;

	public TestRoomster(@NotNull Path folder) {
		Logger.init(mock(LoggingHelper.class));
		Configura configura = Config.builder()
				.format(Format.YAML)
				.module(new SocialismusConfiguraModule())
				.module(new KeystoneModule())
				.feature(PostProcessFeature.defaults())
				.feature(PolymorphicFeature.defaults())
				.feature(new ConditiaFeature())
				.build();
		Config.setConfigured(configura);

		Conditions conditions = new DefaultConditions(ConditionsOptions.builder()
				.reader(new ConfiguraSettings(configura.mapper()))
				.wordings(Arrays.stream(ConditionTexts.Word.values()).map(ConditionTexts.Word::wording).toList())
				.build());
		conditions.register(new PermissionCondition());

		injector = Guice.createInjector(new Services(conditions, texts), new CommonConfiguration(folder, false));
		conditions.scope("roomster").register(get(MemberCondition.class));
		get(RoomsterConditions.class).bind();
	}

	public <T> @NotNull T get(@NotNull Class<T> type) {
		return injector.getInstance(type);
	}

	/**
	 * A player of this server.
	 */
	public @NotNull SocialismusPlayer player(@NotNull String name, @NotNull String... permissions) {
		SocialismusPlayer player = texts.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(UUID.nameUUIDFromBytes(name.getBytes()));
		when(player.getUsername()).thenReturn(name);
		when(player.hasPermission(anyString())).thenAnswer(call -> Set.of(permissions).contains(call.getArgument(0, String.class)));
		when(player.canSee(any())).thenReturn(true);
		when(player.isHostedHere()).thenReturn(true);
		when(player.getAudience()).thenReturn(new RecordingAudience());
		players.put(name.toLowerCase(Locale.ROOT), player);

		return player;
	}

	/**
	 * Takes a player offline.
	 */
	public void quits(@NotNull SocialismusPlayer player) {
		players.remove(player.getUsername().toLowerCase(Locale.ROOT));
	}

	/**
	 * Makes a private room with members.
	 */
	public @NotNull Room room(@NotNull String name, @NotNull SocialismusPlayer owner, @NotNull SocialismusPlayer... members) {
		Room room = get(Rooms.class).create(name, RoomVisibility.PRIVATE, owner).orElseThrow();
		for (SocialismusPlayer member : members) get(Rooms.class).join(room, member);

		return room;
	}

	/**
	 * The last line a player was told, as plain text, empty when they were told nothing.
	 */
	public static @NotNull String told(@NotNull SocialismusPlayer player) {
		List<String> shown = shown(player);

		return shown.isEmpty() ? "" : shown.getLast();
	}

	/**
	 * Everything a player was told, as plain text.
	 */
	public static @NotNull List<String> shown(@NotNull SocialismusPlayer player) {
		return ((RecordingAudience) player.getAudience()).shown();
	}

	public @NotNull ChatContainerService chats() {
		return chats;
	}

	public @NotNull ChatCoordinationService coordination() {
		return coordination;
	}

	public @NotNull EventManager events() {
		return events;
	}

	/**
	 * What staff who watch are asked about.
	 */
	public @NotNull Spying spying() {
		return spying;
	}

	/**
	 * What checks and changes the texts players write.
	 */
	public @NotNull Writings writings() {
		return writings;
	}

	/**
	 * Has a player write in chat, as Socialismus passes it to the modules.
	 */
	public @NotNull ChatReceivedEvent chats(@NotNull SocialismusPlayer player, @NotNull String text) {
		ChatReceivedEvent event = new ChatReceivedEvent(ChatMessage.builder().sender(player).content(Component.text(text)).build());
		focus.onChat(event);

		return event;
	}

	private PlayerRegistry registry() {
		PlayerRegistry registry = mock(PlayerRegistry.class);
		when(registry.getPlayerData(any(UUID.class))).thenAnswer(call -> players.values().stream()
				.filter(player -> player.getUniqueId().equals(call.getArgument(0)))
				.findFirst());
		when(registry.findPlayer(anyString())).thenAnswer(call ->
				Optional.ofNullable(players.get(call.getArgument(0, String.class).toLowerCase(Locale.ROOT))));
		when(registry.getKnownPlayers()).thenAnswer(call -> List.copyOf(players.values()));

		return registry;
	}

	@RequiredArgsConstructor
	private final class Services extends AbstractModule {
		private final Conditions conditions;
		private final TestTexts texts;

		@Override
		@SuppressWarnings("unchecked")
		protected void configure() {
			ChatOwnershipService ownership = mock(ChatOwnershipService.class);
			when(ownership.handles(any())).thenReturn(true);

			bind(Conditions.class).toInstance(conditions);
			bind(TextService.class).toInstance(texts);
			bind(ConditionTexts.class).toInstance(texts.conditionTexts());
			bind(PlayerRegistry.class).toInstance(registry);
			bind(EventManager.class).toInstance(events);
			bind(Stores.class).toInstance(new DefaultStores(new SerializationServiceAdapter()));
			bind(ChatContainerService.class).toInstance(chats);
			bind(ChatCoordinationService.class).toInstance(coordination);
			bind(ChatOwnershipService.class).toInstance(ownership);
			bind(ChatFocus.class).toInstance(focus);
			bind(Writings.class).toInstance(writings);
			bind(Spying.class).toInstance(spying);
			bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(mock(Registry.class));
		}
	}
}
