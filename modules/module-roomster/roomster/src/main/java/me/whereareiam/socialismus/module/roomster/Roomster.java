package me.whereareiam.socialismus.module.roomster;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.socialismus.Reloadable;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.Worker;
import me.whereareiam.socialismus.model.chat.message.ChatMessage;
import me.whereareiam.socialismus.model.resource.ProvidedResource;
import me.whereareiam.socialismus.model.scheduler.PeriodicalRunnableTask;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.roomster.api.RoomActions;
import me.whereareiam.socialismus.module.roomster.api.RoomRights;
import me.whereareiam.socialismus.module.roomster.api.RoomRoles;
import me.whereareiam.socialismus.module.roomster.api.Rooms;
import me.whereareiam.socialismus.module.roomster.api.RoomsterResources;
import me.whereareiam.socialismus.module.roomster.api.model.RoomName;
import me.whereareiam.socialismus.module.roomster.api.model.config.RolesConfig;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterCommands;
import me.whereareiam.socialismus.module.roomster.api.model.config.RoomsterSettings;
import me.whereareiam.socialismus.module.roomster.command.CommandRegistrar;
import me.whereareiam.socialismus.module.roomster.common.CommonConfiguration;
import me.whereareiam.socialismus.module.roomster.common.chat.RoomFocus;
import me.whereareiam.socialismus.module.roomster.common.chat.RoomMessages;
import me.whereareiam.socialismus.module.roomster.common.chat.RoomPlaceholder;
import me.whereareiam.socialismus.module.roomster.common.chat.RoomsChat;
import me.whereareiam.socialismus.module.roomster.common.chat.SpiedRooms;
import me.whereareiam.socialismus.module.roomster.common.condition.MemberCondition;
import me.whereareiam.socialismus.module.roomster.common.condition.RoomsterConditions;
import me.whereareiam.socialismus.module.roomster.common.config.RoomsChatConfig;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RolesProvider;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RoomsChatProvider;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RoomsterCommandsProvider;
import me.whereareiam.socialismus.module.roomster.common.config.provider.RoomsterSettingsProvider;
import me.whereareiam.socialismus.module.roomster.common.room.Capacity;
import me.whereareiam.socialismus.module.roomster.common.room.RoomActivity;
import me.whereareiam.socialismus.module.roomster.network.RoomsterNetwork;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.registry.WorkerProcessor;
import me.whereareiam.socialismus.registry.base.Registry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.chat.render.ChatPlaceholderResolver;
import me.whereareiam.socialismus.service.resource.ResourceProvider;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.store.Stores;
import me.whereareiam.socialismus.writing.Writings;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

/**
 * Chat rooms players make themselves.
 */
@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Roomster implements SocialisticModule, ResourceProvider {
	private static final String ID = "roomster";
	private static final String NETWORK = "socialismus-network";
	private static final String DATABASE = "socialismus-database";
	private static final String DIALOGUE = "dialogue";
	/**
	 * How often the unused rooms are looked for.
	 */
	private static final long CLEANUP_MILLIS = Duration.ofMinutes(30).toMillis();

	private final Injector parentInjector;
	private final Registry<Reloadable> reloadableRegistry;
	private Injector injector;
	private Worker<ChatMessage> worker;
	// Set only while SocialismusNetwork is enabled, so its classes load only then.
	private RoomsterNetwork network;

	@Override
	public void enable(@NotNull ModuleContext context) {
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Roomster.class, context.dataFolder()));

		injector = Guice.createInjector(
				new RoomsterInjectorConfiguration(parentInjector),
				new CommonConfiguration(context.dataFolder(), isEnabled(DIALOGUE))
		);
		// Writes every document, so an administrator finds them all after the first start.
		Stream.of(RoomsterSettings.class, RolesConfig.class, RoomsChatConfig.class, RoomsterCommands.class).forEach(injector::getInstance);

		context.conditions().register(injector.getInstance(MemberCondition.class));
		// A list that cannot be bound stops the module, naming the list.
		injector.getInstance(RoomsterConditions.class).bind();
		injector.getInstance(Spying.class).add(injector.getInstance(SpiedRooms.class));
		injector.getInstance(Writings.class).addPlace(RoomName.PLACE);
		injector.getInstance(CommandRegistrar.class).registerCommands();
		if (isEnabled(NETWORK))
			network = RoomsterNetwork.attach(parentInjector.getInstance(ResourceRegistry.class), injector).orElse(null);

		injector.getInstance(RoomsChat.class).add();
		injector.getInstance(RoomFocus.class).watch(injector.getInstance(Stores.class));
		worker = injector.getInstance(RoomMessages.class).worker();
		workers().addWorker(worker);
		placeholders().register(injector.getInstance(RoomPlaceholder.class));
		listeners().forEach(eventManager()::register);
		cleanUp();

		if (!isEnabled(DATABASE))
			Logger.warn("Roomster keeps its rooms only until the server stops. Install SocialismusDatabase to keep them.");
	}

	@Override
	public void disable() {
		parentInjector.getInstance(Scheduler.class).cancelByModule(ID);
		injector.getInstance(RoomFocus.class).close();
		injector.getInstance(Spying.class).remove(SpiedRooms.ID);
		injector.getInstance(Writings.class).removePlace(RoomName.PLACE);
		listeners().forEach(eventManager()::unregister);
		placeholders().unregister(injector.getInstance(RoomPlaceholder.class));
		workers().removeWorker(worker);
		injector.getInstance(RoomsChat.class).remove();
		if (network != null) network.detach();
		network = null;

		injector.getInstance(RoomsterConditions.class).close();
		Stream.of(
				RoomsterSettingsProvider.class,
				RolesProvider.class,
				RoomsChatProvider.class,
				RoomsterCommandsProvider.class
		).map(injector::getInstance).forEach(reloadableRegistry::unregister);
	}

	@Override
	public @NotNull List<ProvidedResource<?>> provideResources() {
		return List.of(
				ProvidedResource.of(RoomsterResources.ROOMS, injector.getInstance(Rooms.class)),
				ProvidedResource.of(RoomsterResources.ROLES, injector.getInstance(RoomRoles.class)),
				ProvidedResource.of(RoomsterResources.RIGHTS, injector.getInstance(RoomRights.class)),
				ProvidedResource.of(RoomsterResources.ACTIONS, injector.getInstance(RoomActions.class))
		);
	}

	private void cleanUp() {
		parentInjector.getInstance(Scheduler.class).schedule(PeriodicalRunnableTask.builder()
				.module(ID)
				.delay(CLEANUP_MILLIS)
				.period(CLEANUP_MILLIS)
				.runnable(injector.getInstance(RoomActivity.class)::deleteUnused)
				.build(), true);
	}

	private List<EventListener> listeners() {
		return List.of(
				injector.getInstance(RoomsterConditions.class),
				injector.getInstance(RoomsChat.class),
				injector.getInstance(RoomMessages.class),
				injector.getInstance(SpiedRooms.class),
				injector.getInstance(Capacity.class)
		);
	}

	private WorkerProcessor<ChatMessage> workers() {
		return parentInjector.getInstance(Key.get(new TypeLiteral<WorkerProcessor<ChatMessage>>() {}));
	}

	private Registry<ChatPlaceholderResolver> placeholders() {
		return parentInjector.getInstance(Key.get(new TypeLiteral<Registry<ChatPlaceholderResolver>>() {}));
	}

	/**
	 * Returns whether a module Roomster optionally depends on is enabled, whose API or conditions it reaches only then.
	 */
	private boolean isEnabled(String id) {
		return parentInjector.getInstance(Extensions.class).find(id)
				.filter(module -> module.getState() == ExtensionState.ENABLED)
				.isPresent();
	}

	private EventManager eventManager() {
		return parentInjector.getInstance(EventManager.class);
	}
}
