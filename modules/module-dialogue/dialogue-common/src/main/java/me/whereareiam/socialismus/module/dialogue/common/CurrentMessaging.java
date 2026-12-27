package me.whereareiam.socialismus.module.dialogue.common;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.event.EventListener;
import me.whereareiam.socialismus.event.base.SocialisticEvent;
import me.whereareiam.socialismus.event.resource.ResourceRegisteredEvent;
import me.whereareiam.socialismus.event.resource.ResourceUnregisteredEvent;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.module.dialogue.api.DialogueResources;
import me.whereareiam.socialismus.module.dialogue.api.MessageProvider;
import me.whereareiam.socialismus.module.dialogue.api.store.DialogueStores;
import me.whereareiam.socialismus.module.dialogue.api.store.IgnoreStore;
import me.whereareiam.socialismus.module.dialogue.api.store.PreferencesStore;
import me.whereareiam.socialismus.module.dialogue.common.provider.DefaultMessageProvider;
import me.whereareiam.socialismus.module.dialogue.common.store.SharedStores;
import me.whereareiam.socialismus.registry.ResourceRegistry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The message system in use: Dialogue's own, on Socialismus's stores, unless another module offers a
 * {@link MessageProvider} or {@link DialogueStores} of its own. Whoever needs either asks here each time, so Dialogue is
 * back to its own as soon as that module stops.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class CurrentMessaging implements EventListener {
	private final Provider<DefaultMessageProvider> ownProvider;
	private final SharedStores ownStores;
	private final ResourceRegistry resources;

	private volatile @Nullable MessageProvider provider;
	private volatile @Nullable DialogueStores stores;

	/**
	 * Takes what other modules offer already, such as after Dialogue alone was reloaded.
	 */
	public void start() {
		resources.get(DialogueResources.PROVIDER).ifPresent(this::use);
		resources.get(DialogueResources.STORES).ifPresent(this::use);
	}

	/**
	 * Returns the message system.
	 */
	public @NotNull MessageProvider provider() {
		MessageProvider outside = provider;

		return outside == null ? ownProvider.get() : outside;
	}

	/**
	 * Returns where Dialogue's own message system keeps its data.
	 */
	public @NotNull DialogueStores stores() {
		DialogueStores outside = stores;

		return outside == null ? ownStores : outside;
	}

	/**
	 * Returns the one list of whom each player ignores: the provider's, or else the stores'.
	 */
	public @NotNull IgnoreStore ignores() {
		return provider().ignores().orElseGet(() -> stores().ignores());
	}

	/**
	 * Returns what players decided about their messages: the provider's, or else the stores'.
	 */
	public @NotNull PreferencesStore preferences() {
		return provider().preferences().orElseGet(() -> stores().preferences());
	}

	@SocialisticEvent
	public void onResourceRegistered(ResourceRegisteredEvent event) {
		event.resource(DialogueResources.PROVIDER).ifPresent(this::use);
		event.resource(DialogueResources.STORES).ifPresent(this::use);
	}

	@SocialisticEvent
	public void onResourceUnregistered(ResourceUnregisteredEvent event) {
		if (event.resource(DialogueResources.PROVIDER).isPresent()) {
			provider = null;
			Logger.info("Dialogue handles private messages itself again");
		}
		if (event.resource(DialogueResources.STORES).isPresent()) {
			stores = null;
			Logger.info("Dialogue keeps its data in Socialismus's stores again");
		}
	}

	private void use(MessageProvider offered) {
		provider = offered;
		Logger.info("Dialogue hands private messages to %s", offered.getClass().getSimpleName());
	}

	private void use(DialogueStores offered) {
		stores = offered;
		Logger.info("Dialogue keeps its data in %s", offered.getClass().getSimpleName());
	}
}
