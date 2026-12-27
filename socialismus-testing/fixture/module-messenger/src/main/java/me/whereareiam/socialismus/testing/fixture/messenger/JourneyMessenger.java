package me.whereareiam.socialismus.testing.fixture.messenger;

import com.google.inject.Inject;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.EventManager;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.chat.ChatReceivedEvent;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.resource.ProvidedResource;
import me.whereareiam.socialismus.module.ModuleContext;
import me.whereareiam.socialismus.module.SocialisticModule;
import me.whereareiam.socialismus.module.dialogue.api.DialogueResources;
import me.whereareiam.socialismus.module.dialogue.api.model.Participant;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import me.whereareiam.socialismus.service.resource.ResourceProvider;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The module that replaces Dialogue's message system with {@link WebsiteMessages}, until a player writes
 * {@code withdraw} in chat. Whoever writes {@code post} in chat gets a message from the website.
 */
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class JourneyMessenger implements SocialisticModule, ResourceProvider, EventListener {
	private final ResourceRegistry resources;
	private final EventManager events;
	private WebsiteMessages messages;

	@Override
	public void enable(@NotNull ModuleContext context) {
		messages = new WebsiteMessages(resources.get(DialogueResources.DELIVERY).orElseThrow());
		events.register(this);
	}

	@Override
	public void disable() {
		events.unregister(this);
	}

	@Override
	public @NotNull List<ProvidedResource<?>> provideResources() {
		return List.of(ProvidedResource.of(DialogueResources.PROVIDER, messages));
	}

	@SocialisticEvent
	public void onChat(ChatReceivedEvent event) {
		String text = event.getChatMessage().getContent().toString();
		SocialismusPlayer sender = event.getChatMessage().getSender();

		if (text.contains("post")) messages.writeFromWebsite(new Participant(sender.getUniqueId(), sender.getUsername()));
		if (text.contains("withdraw")) resources.unregister(DialogueResources.PROVIDER, messages);
	}
}
