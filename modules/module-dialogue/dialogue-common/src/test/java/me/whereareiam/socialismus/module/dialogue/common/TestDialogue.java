package me.whereareiam.socialismus.module.dialogue.common;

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
import me.whereareiam.socialismus.common.event.EventController;
import me.whereareiam.socialismus.common.player.DefaultPlayerRegistry;
import me.whereareiam.socialismus.common.store.DefaultStores;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.common.writing.DefaultWritings;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.ResourceRegistryAdapter;
import me.whereareiam.socialismus.module.dialogue.api.DialogueService;
import me.whereareiam.socialismus.module.dialogue.api.model.WrittenMessage;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.text.DialogueMessages;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.moderation.MessageSpying;
import me.whereareiam.socialismus.module.dialogue.common.unread.Departures;
import me.whereareiam.socialismus.module.dialogue.common.unread.JoinSummary;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.chat.ChatOwnershipService;
import me.whereareiam.socialismus.service.chat.focus.ChatFocus;
import me.whereareiam.socialismus.service.condition.ConditionTexts;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.style.Styles;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Dialogue as a server runs it, with its default files in a folder of the test, Socialismus's stores, resources,
 * conditions and texts, and players who record what they are told. Tests with the same stores are servers of one
 * network, or one server before and after a restart.
 */
public final class TestDialogue {
	private final EventController events = new EventController();
	private final PlayerRegistry players = new DefaultPlayerRegistry(events);
	private final ResourceRegistry resources = new ResourceRegistryAdapter(events);
	private final Writings writings = new DefaultWritings(new GeneratedChatMessages());
	private final Spying spying = mock(Spying.class);
	private final Scheduler scheduler = mock(Scheduler.class);
	private final TestTexts texts = TestTexts.of(DialogueMessages.class);
	private final List<Runnable> scheduled = new ArrayList<>();
	private final Injector injector;

	public TestDialogue(@NotNull Path folder) {
		this(folder, stores());
	}

	public TestDialogue(@NotNull Path folder, @NotNull Stores stores) {
		Logger.init(mock(LoggingHelper.class));
		doAnswer(call -> scheduled.add(call.getArgument(0, DelayedRunnableTask.class).getRunnable()))
				.when(scheduler).schedule(any(DelayedRunnableTask.class), anyBoolean());

		injector = Guice.createInjector(new Services(conditions(), stores), new CommonConfiguration(folder));
		get(DialogueConditions.class).bind();
		writings.addPlace(WrittenMessage.PLACE);
		get(CurrentMessaging.class).start();
		Stream.<Class<? extends EventListener>>of(
				CurrentMessaging.class,
				Participants.class,
				Departures.class,
				JoinSummary.class,
				MessageSpying.class
		).map(this::get).forEach(events::register);
	}

	/**
	 * Stores in memory, to hand to several servers.
	 */
	public static @NotNull Stores stores() {
		return new DefaultStores(new SerializationServiceAdapter());
	}

	public <T> @NotNull T get(@NotNull Class<T> type) {
		return injector.getInstance(type);
	}

	public @NotNull DialogueService service() {
		return get(DialogueService.class);
	}

	public @NotNull DialogueSettings settings() {
		return get(DialogueSettings.class);
	}

	public @NotNull ResourceRegistry resources() {
		return resources;
	}

	public @NotNull EventManager events() {
		return events;
	}

	public @NotNull Writings writings() {
		return writings;
	}

	public @NotNull Spying spying() {
		return spying;
	}

	/**
	 * Has a player join, whose unique id follows from their name.
	 */
	public @NotNull SocialismusPlayer joins(@NotNull String name, @NotNull String... permissions) {
		return joins(TestDataBuilder.participant(name).getUniqueId(), name, permissions);
	}

	/**
	 * Has a player join under any name.
	 */
	public @NotNull SocialismusPlayer joins(@NotNull UUID uniqueId, @NotNull String name, @NotNull String... permissions) {
		RecordingAudience audience = new RecordingAudience();
		SocialismusPlayer player = texts.sending(mock(SocialismusPlayer.class));
		when(player.getUniqueId()).thenReturn(uniqueId);
		when(player.getUsername()).thenReturn(name);
		when(player.hasPermission(anyString())).thenAnswer(call -> Set.of(permissions).contains(call.getArgument(0, String.class)));
		when(player.canSee(any())).thenReturn(true);
		when(player.isHostedHere()).thenReturn(true);
		when(player.getAudience()).thenReturn(audience);
		doAnswer(call -> {
			audience.sendMessage(call.getArgument(0, Component.class));
			return null;
		}).when(player).sendMessage(any(Component.class));
		players.syncPlayerData(player);

		return player;
	}

	/**
	 * Has a player leave.
	 */
	public void quits(@NotNull SocialismusPlayer player) {
		players.removePlayerData(player.getUniqueId());
	}

	/**
	 * Lets everything that was put off happen.
	 */
	public void later() {
		List<Runnable> due = List.copyOf(scheduled);
		scheduled.clear();
		due.forEach(Runnable::run);
	}

	/**
	 * Waits for what an event does on a thread of its own.
	 */
	public static void eventually(@NotNull BooleanSupplier happened) {
		assertTimeoutPreemptively(Duration.ofSeconds(5), () -> {
			while (!happened.getAsBoolean()) Thread.sleep(5);
		});
	}

	/**
	 * Everything a player was told, as plain text.
	 */
	public static @NotNull List<String> shown(@NotNull SocialismusPlayer player) {
		return audience(player).shown();
	}

	/**
	 * Everything a player was told, with its looks and clicks.
	 */
	public static @NotNull List<Component> lines(@NotNull SocialismusPlayer player) {
		return audience(player).lines();
	}

	private static RecordingAudience audience(SocialismusPlayer player) {
		return (RecordingAudience) player.getAudience();
	}

	private static Conditions conditions() {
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

		return conditions;
	}

	@RequiredArgsConstructor
	private final class Services extends AbstractModule {
		private final Conditions conditions;
		private final Stores stores;

		@Override
		@SuppressWarnings("unchecked")
		protected void configure() {
			ChatOwnershipService ownership = mock(ChatOwnershipService.class);
			when(ownership.handles(any())).thenReturn(true);

			bind(Conditions.class).toInstance(conditions);
			bind(TextService.class).toInstance(texts);
			bind(ConditionTexts.class).toInstance(texts.conditionTexts());
			bind(PlayerRegistry.class).toInstance(players);
			bind(ResourceRegistry.class).toInstance(resources);
			bind(EventManager.class).toInstance(events);
			bind(Stores.class).toInstance(stores);
			bind(Scheduler.class).toInstance(scheduler);
			bind(ChatOwnershipService.class).toInstance(ownership);
			bind(ChatFocus.class).toInstance(new DefaultChatFocus(players, events));
			bind(Styles.class).toInstance(new TestStyles());
			bind(Writings.class).toInstance(writings);
			bind(Spying.class).toInstance(spying);
			bind(new TypeLiteral<Registry<Reloadable>>() {}).toInstance(mock(Registry.class));
		}
	}
}
