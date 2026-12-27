package me.whereareiam.socialismus.module.dialogue.network;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.scheduler.DelayedRunnableTask;
import me.whereareiam.socialismus.module.dialogue.api.MessageDelivery;
import me.whereareiam.socialismus.module.dialogue.api.model.Message;
import me.whereareiam.socialismus.module.dialogue.api.model.MessageOutcome;
import me.whereareiam.socialismus.module.dialogue.common.delivery.RemoteDelivery;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import me.whereareiam.socialismus.module.network.api.model.Origin;
import me.whereareiam.socialismus.module.network.api.player.NetworkPlayer;
import me.whereareiam.socialismus.module.network.api.replication.ReplicatedChannel;
import me.whereareiam.socialismus.service.Scheduler;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Delivers private messages through SocialismusNetwork: a message goes to the node that hosts its recipient, which
 * shows it like one written there and answers whether it did. A node that does not answer within
 * {@code messaging.confirmation} did not deliver it.
 */
public final class DialogueNetworkDelivery implements RemoteDelivery {
	static final String MESSAGES = "dialogue:messages";
	static final String CONFIRMATIONS = "dialogue:confirmations";

	private final NetworkService network;
	private final ReplicatedChannel<MessageRecord> messages;
	private final ReplicatedChannel<ConfirmationRecord> confirmations;
	private final MessageDelivery localDelivery;
	private final Scheduler scheduler;
	private final Supplier<Duration> confirmation;
	private final Map<String, CompletableFuture<Boolean>> awaiting = new ConcurrentHashMap<>();

	public DialogueNetworkDelivery(
			@NotNull NetworkService network,
			@NotNull MessageDelivery localDelivery,
			@NotNull Scheduler scheduler,
			@NotNull Supplier<Duration> confirmation
	) {
		this.network = network;
		this.messages = network.replication().channel(MESSAGES, MessageRecord.class);
		this.confirmations = network.replication().channel(CONFIRMATIONS, ConfirmationRecord.class);
		this.localDelivery = localDelivery;
		this.scheduler = scheduler;
		this.confirmation = confirmation;

		messages.subscribe(this::receive);
		confirmations.subscribe(this::confirm);
	}

	@Override
	public @NotNull CompletableFuture<Boolean> deliver(@NotNull Message message) {
		Optional<NetworkPlayer> recipient = network.players().find(message.getRecipient().getUniqueId());
		if (recipient.isEmpty()) return CompletableFuture.completedFuture(false);

		CompletableFuture<Boolean> answer = new CompletableFuture<>();
		awaiting.put(message.getId(), answer);
		messages.publish(new MessageRecord(recipient.get().getNode().value(), message));

		scheduler.schedule(DelayedRunnableTask.builder()
				.module("dialogue")
				.delay(confirmation.get().toMillis())
				.runnable(() -> expire(message.getId()))
				.build());

		return answer;
	}

	/**
	 * Stops waiting for answers: what no node confirmed yet counts as not delivered.
	 */
	public void close() {
		List.copyOf(awaiting.keySet()).forEach(id -> answer(id, false));
	}

	private void receive(MessageRecord record, Origin origin) {
		if (!isMine(record.getTarget()) || origin.getNode() == null) return;

		boolean delivered = localDelivery.deliver(record.getMessage()).filter(MessageOutcome::isTaken).isPresent();
		confirmations.publish(new ConfirmationRecord(origin.getNode().value(), record.getMessage().getId(), delivered));
	}

	private void confirm(ConfirmationRecord record, Origin origin) {
		if (isMine(record.getTarget())) answer(record.getMessageId(), record.isDelivered());
	}

	private void expire(String id) {
		if (answer(id, false)) Logger.debug("No node confirmed the private message %s in time", id);
	}

	private boolean answer(String id, boolean delivered) {
		CompletableFuture<Boolean> answer = awaiting.remove(id);

		return answer != null && answer.complete(delivered);
	}

	private boolean isMine(String target) {
		return target != null && network.self().getId().equals(NodeId.of(target));
	}
}
