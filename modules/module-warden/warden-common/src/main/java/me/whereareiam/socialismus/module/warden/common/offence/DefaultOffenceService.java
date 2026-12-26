package me.whereareiam.socialismus.module.warden.common.offence;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.warden.api.OffenceService;
import me.whereareiam.socialismus.module.warden.api.model.config.WardenSettings;
import me.whereareiam.socialismus.module.warden.api.model.offence.Offences;
import me.whereareiam.socialismus.module.warden.common.WardenStores;
import me.whereareiam.socialismus.store.Store;
import me.whereareiam.socialismus.store.Stores;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

@Singleton
public class DefaultOffenceService implements OffenceService {
	/**
	 * How many offences against one rule are kept, the latest ones, so a player who floods the chat fills no store.
	 */
	public static final int KEPT = 100;

	private static final Duration FORGET_AFTER = Duration.ofDays(30);

	private final Store<UUID, Offences> store;
	private final Provider<WardenSettings> settings;
	private final Clock clock;

	@Inject
	public DefaultOffenceService(@NotNull Stores stores, @NotNull Provider<WardenSettings> settings, @NotNull Clock clock) {
		this.store = stores.of(WardenStores.OFFENCES);
		this.settings = settings;
		this.clock = clock;
	}

	/**
	 * Counts an offence.
	 *
	 * @param player who broke a rule
	 * @param rule   the rule's id
	 * @return when the player broke the rule, the oldest first and this offence last
	 */
	public synchronized @NotNull List<Instant> count(@NotNull SocialismusPlayer player, @NotNull String rule) {
		Instant now = clock.instant();
		Map<String, List<Instant>> rules = store.get(player.getUniqueId())
				.map(this::remembered)
				.orElseGet(TreeMap::new);

		List<Instant> times = new ArrayList<>(rules.getOrDefault(rule, List.of()));
		times.add(now);
		List<Instant> kept = List.copyOf(times.subList(Math.max(0, times.size() - KEPT), times.size()));
		rules.put(rule, kept);
		store.put(player.getUniqueId(), new Offences(player.getUsername(), rules), forgetAfter());

		return kept;
	}

	@Override
	public @NotNull Optional<Offences> find(@NotNull String username) {
		return entry(username)
				.map(entry -> new Offences(entry.getValue().getPlayer(), remembered(entry.getValue())))
				.filter(offences -> !offences.getRules().isEmpty());
	}

	@Override
	public synchronized @NotNull Optional<Offences> forgive(@NotNull String username) {
		Optional<Offences> forgiven = find(username);
		entry(username).ifPresent(entry -> store.remove(entry.getKey()));

		return forgiven;
	}

	/**
	 * Returns how long an offence counts.
	 *
	 * @return the time
	 */
	public @NotNull Duration forgetAfter() {
		Duration written = settings.get().getForgetAfter();

		return written == null || !written.isPositive() ? FORGET_AFTER : written;
	}

	private Optional<Map.Entry<UUID, Offences>> entry(String username) {
		return store.entries().entrySet().stream()
				.filter(entry -> username.equalsIgnoreCase(entry.getValue().getPlayer()))
				.findFirst();
	}

	private Map<String, List<Instant>> remembered(Offences offences) {
		Instant start = clock.instant().minus(forgetAfter());
		Map<String, List<Instant>> rules = new TreeMap<>();
		offences.getRules().forEach((rule, times) -> {
			List<Instant> remembered = times.stream().filter(time -> time.isAfter(start)).toList();
			if (!remembered.isEmpty()) rules.put(rule, remembered);
		});

		return rules;
	}
}
