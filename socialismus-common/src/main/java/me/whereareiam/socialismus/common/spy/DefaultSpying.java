package me.whereareiam.socialismus.common.spy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.semantica.Message;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.registry.PlayerRegistry;
import me.whereareiam.socialismus.service.spy.SpySettings;
import me.whereareiam.socialismus.service.spy.SpySubject;
import me.whereareiam.socialismus.service.spy.Spying;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class DefaultSpying implements Spying {
	private final SpySubjects subjects;
	private final Watchers watchers;
	private final SpyNotices notices;
	private final SpyToggle toggle;
	private final PlayerRegistry players;

	@Override
	public void add(@NotNull SpySubject subject) {
		subjects.add(subject);
	}

	@Override
	public void remove(@NotNull String id) {
		subjects.remove(id);
	}

	@Override
	public boolean hides(@NotNull String subject, @NotNull SocialismusPlayer player) {
		return subjects.find(subject).map(bound -> bound.hides(player)).orElse(true);
	}

	@Override
	public @NotNull Collection<SocialismusPlayer> watching(@NotNull String subject, @NotNull Collection<String> details) {
		Optional<BoundSubject> bound = subjects.find(subject);
		if (bound.isEmpty() || !bound.get().isEnabled()) return List.of();

		return players.getPlayers().stream()
				.filter(player -> watchers.of(player.getUniqueId()).sees(subject, details))
				.filter(bound.get()::isOpenTo)
				.toList();
	}

	@Override
	public void notify(@NotNull String subject, @NotNull SocialismusPlayer player, @NotNull Message notice) {
		Optional<BoundSubject> bound = subjects.find(subject);
		if (bound.isEmpty()) return;

		SpySettings.Notice settings = bound.get().getSubject().settings().getNotice();
		if (!settings.isEnabled() || bound.get().hides(player)) return;
		if (notices.isDue(player.getUniqueId(), subject, settings.getRepeat())) player.send(notice);
	}

	@Override
	public void toggle(@NotNull SocialismusPlayer player, @Nullable String subject, @Nullable String detail) {
		if (subject == null) toggle.everything(player);
		else toggle.subject(player, subject, detail);
	}

	@Override
	public @NotNull Collection<SpySubject> open(@NotNull SocialismusPlayer player) {
		return subjects.all().stream()
				.filter(bound -> bound.isOpenTo(player))
				.map(BoundSubject::getSubject)
				.toList();
	}
}
