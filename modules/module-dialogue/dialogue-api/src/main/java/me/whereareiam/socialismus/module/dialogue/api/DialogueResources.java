package me.whereareiam.socialismus.module.dialogue.api;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.socialismus.model.resource.ResourceKey;
import me.whereareiam.socialismus.module.dialogue.api.store.DialogueStores;

/**
 * What Dialogue shares with other modules through Socialismus's resources. A module that depends on {@code dialogue}
 * finds {@link #SERVICE} and {@link #DELIVERY} there, and offers {@link #PROVIDER} or {@link #STORES} to replace a part
 * of Dialogue for as long as it runs.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DialogueResources {
	/**
	 * Offered by Dialogue: sending private messages and reading those that wait.
	 */
	public static final ResourceKey<DialogueService> SERVICE = ResourceKey.create("dialogue", "service", DialogueService.class);

	/**
	 * Offered by Dialogue: showing a message to a player of this server.
	 */
	public static final ResourceKey<MessageDelivery> DELIVERY = ResourceKey.create("dialogue", "delivery", MessageDelivery.class);

	/**
	 * Offered to Dialogue: the message system it uses instead of its own.
	 */
	public static final ResourceKey<MessageProvider> PROVIDER = ResourceKey.create("dialogue", "provider", MessageProvider.class);

	/**
	 * Offered to Dialogue: where its own message system keeps its data instead of Socialismus's stores.
	 */
	public static final ResourceKey<DialogueStores> STORES = ResourceKey.create("dialogue", "stores", DialogueStores.class);
}
