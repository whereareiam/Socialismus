package me.whereareiam.socialismus.module.warden.network;

import me.whereareiam.socialismus.module.warden.common.reaction.StaffNotice;
import me.whereareiam.socialismus.module.warden.common.reaction.StaffNotices;
import me.whereareiam.socialismus.module.network.api.NetworkService;
import me.whereareiam.socialismus.module.network.api.replication.ReplicatedChannel;
import org.jetbrains.annotations.NotNull;

/**
 * Tells the staff on other nodes of rules broken here, and the staff here of those broken there.
 */
public final class NetworkNotices implements StaffNotices.Publisher {
	static final String CHANNEL = "warden:notices";

	private final ReplicatedChannel<NoticeRecord> channel;
	private final StaffNotices notices;
	private volatile boolean closed;

	public NetworkNotices(@NotNull NetworkService network, @NotNull StaffNotices notices) {
		this.channel = network.replication().channel(CHANNEL, NoticeRecord.class);
		this.notices = notices;

		channel.subscribe((record, origin) -> receive(record));
	}

	@Override
	public void publish(@NotNull StaffNotice notice) {
		channel.publish(new NoticeRecord(
				notice.getPlayer(),
				notice.getRules(),
				notice.getPlace(),
				notice.getMessage(),
				notice.getWordedBy(),
				notice.getStep()
		));
	}

	/**
	 * Stops taking records, once Warden leaves the network.
	 */
	public void close() {
		closed = true;
	}

	private void receive(NoticeRecord record) {
		if (closed || record.getPlayer() == null || record.getRules() == null) return;
		if (record.getPlace() == null || record.getWordedBy() == null) return;

		notices.show(StaffNotice.builder()
				.player(record.getPlayer())
				.rules(record.getRules())
				.place(record.getPlace())
				.message(record.getMessage())
				.wordedBy(record.getWordedBy())
				.step(record.getStep())
				.build());
	}
}
