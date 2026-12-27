package me.whereareiam.socialismus.module.dialogue;

import com.google.inject.Guice;
import com.google.inject.Inject;
import com.google.inject.Injector;
import lombok.RequiredArgsConstructor;
import me.whereareiam.chassis.Extensions;
import me.whereareiam.chassis.type.ExtensionState;
import me.whereareiam.configura.Config;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.resource.ProvidedResource;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.dialogue.api.DialogueResources;
import me.whereareiam.socialismus.module.dialogue.api.DialogueService;
import me.whereareiam.socialismus.module.dialogue.api.MessageDelivery;
import me.whereareiam.socialismus.module.dialogue.api.model.WrittenMessage;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueCommands;
import me.whereareiam.socialismus.module.dialogue.api.model.config.DialogueSettings;
import me.whereareiam.socialismus.module.dialogue.api.model.config.MessagingFormats;
import me.whereareiam.socialismus.module.dialogue.api.model.config.ModerationFormats;
import me.whereareiam.socialismus.module.dialogue.command.CommandRegistrar;
import me.whereareiam.socialismus.module.dialogue.common.CommonConfiguration;
import me.whereareiam.socialismus.module.dialogue.common.CurrentMessaging;
import me.whereareiam.socialismus.module.dialogue.common.Participants;
import me.whereareiam.socialismus.module.dialogue.common.condition.DialogueConditions;
import me.whereareiam.socialismus.module.dialogue.common.condition.IgnoresCondition;
import me.whereareiam.socialismus.module.dialogue.common.config.migration.DialogueConfigMigrations;
import me.whereareiam.socialismus.module.dialogue.common.control.IgnoredChat;
import me.whereareiam.socialismus.module.dialogue.common.conversation.ConversationMode;
import me.whereareiam.socialismus.module.dialogue.common.moderation.MessageSpying;
import me.whereareiam.socialismus.module.dialogue.common.moderation.SpiedMessages;
import me.whereareiam.socialismus.module.dialogue.common.unread.Departures;
import me.whereareiam.socialismus.module.dialogue.common.unread.JoinSummary;
import me.whereareiam.socialismus.module.dialogue.network.DialogueNetwork;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.service.Scheduler;
import me.whereareiam.socialismus.service.resource.ResourceProvider;
import me.whereareiam.socialismus.service.spy.Spying;
import me.whereareiam.socialismus.service.text.TextService;
import me.whereareiam.socialismus.writing.Writings;
import me.whereareiam.strata.Strata;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

/**
 * Private messages, whose message system another module may replace through {@link DialogueResources}.
 */
@SuppressWarnings("unused")
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class Dialogue implements SocialisticModule, ResourceProvider {
	private static final String ID = "dialogue";
	private static final String NETWORK = "socialismus-network";
	private static final String DATABASE = "socialismus-database";

	private final Injector parentInjector;
	private Injector injector;
	// Set only while SocialismusNetwork is enabled, so its classes load only then.
	private DialogueNetwork network;

	@Override
	public void enable(@NotNull ModuleContext context) {
		Path dataFolder = context.dataFolder();
		TextService texts = parentInjector.getInstance(TextService.class);
		context.onClose(texts.add(context.descriptor().getId(), Dialogue.class, dataFolder));
		new Strata(List.of(DialogueConfigMigrations.on(Config.configured(), dataFolder))).migrate();

		injector = Guice.createInjector(
				new DialogueInjectorConfiguration(parentInjector),
				new CommonConfiguration(dataFolder)
		);

		// Writes every document, so an administrator finds them all after the first start.
		Stream.of(
				DialogueSettings.class,
				DialogueCommands.class,
				MessagingFormats.class,
				ModerationFormats.class
		).forEach(injector::getInstance);
		// A list that cannot be bound stops the module, naming the list.
		injector.getInstance(DialogueConditions.class).bind();
		// dialogue:ignores, for other modules' lists, such as the players Mentionator tags.
		context.conditions().register(injector.getInstance(IgnoresCondition.class));

		injector.getInstance(Spying.class).add(injector.getInstance(SpiedMessages.class));
		injector.getInstance(Writings.class).addPlace(WrittenMessage.PLACE);
		injector.getInstance(CommandRegistrar.class).registerCommands();
		if (isEnabled(NETWORK))
			network = DialogueNetwork.attach(parentInjector.getInstance(ResourceRegistry.class), injector).orElse(null);
		injector.getInstance(CurrentMessaging.class).start();
		listeners().forEach(eventManager()::register);
		injector.getInstance(Participants.class).start();

		if (!isEnabled(DATABASE) && injector.getInstance(DialogueSettings.class).getMessaging().getOffline().isEnabled())
			Logger.warn("Dialogue keeps messages to players who are away only until the server stops. Install SocialismusDatabase to keep them.");
	}

	@Override
	public void disable() {
		if (network != null) {
			network.detach();
			network = null;
		}
		injector.getInstance(ConversationMode.class).close();
		listeners().forEach(eventManager()::unregister);
		injector.getInstance(Scheduler.class).cancelByModule(ID);
		injector.getInstance(Spying.class).remove(SpiedMessages.ID);
		injector.getInstance(DialogueConditions.class).close();
		injector.getInstance(Writings.class).removePlace(WrittenMessage.PLACE);
	}

	@Override
	public @NotNull List<ProvidedResource<?>> provideResources() {
		return List.of(
				ProvidedResource.of(DialogueResources.SERVICE, injector.getInstance(DialogueService.class)),
				ProvidedResource.of(DialogueResources.DELIVERY, injector.getInstance(MessageDelivery.class))
		);
	}

	private List<EventListener> listeners() {
		return List.of(
				injector.getInstance(CurrentMessaging.class),
				injector.getInstance(Participants.class),
				injector.getInstance(Departures.class),
				injector.getInstance(JoinSummary.class),
				injector.getInstance(DialogueConditions.class),
				injector.getInstance(IgnoredChat.class),
				injector.getInstance(MessageSpying.class)
		);
	}

	/**
	 * Returns whether a module Dialogue optionally depends on is enabled, whose API it reaches only then.
	 */
	private boolean isEnabled(String id) {
		return parentInjector.getInstance(Extensions.class).find(id)
				.filter(module -> module.getState() == ExtensionState.ENABLED)
				.isPresent();
	}

	private EventManager eventManager() {
		return injector.getInstance(EventManager.class);
	}
}
