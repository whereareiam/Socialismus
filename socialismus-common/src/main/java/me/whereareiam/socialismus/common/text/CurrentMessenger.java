package me.whereareiam.socialismus.common.text;

import lombok.RequiredArgsConstructor;
import me.whereareiam.keystone.Displays;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.Parts;
import me.whereareiam.keystone.Recipient;
import me.whereareiam.keystone.Showing;
import me.whereareiam.keystone.model.Banner;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.Value;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

/**
 * The messenger Socialismus hands out: it stays the same across reloads, and each call goes to the messenger the
 * language settings built last, so libraries that keep it, such as Commandant, follow a reload.
 */
@RequiredArgsConstructor
final class CurrentMessenger implements Messenger<SocialismusSender, Component> {
	private final Supplier<Messenger<SocialismusSender, Component>> current;

	@Override
	public @NotNull Showing send(@NotNull SocialismusSender sender, @NotNull Message message) {
		return current.get().send(sender, message);
	}

	@Override
	public @NotNull Showing send(@NotNull Iterable<? extends SocialismusSender> senders, @NotNull Message message) {
		return current.get().send(senders, message);
	}

	@Override
	public @NotNull Showing send(@NotNull SocialismusSender sender, @NotNull Display display) {
		return current.get().send(sender, display);
	}

	@Override
	public @NotNull Showing send(@NotNull Iterable<? extends SocialismusSender> senders, @NotNull Display display) {
		return current.get().send(senders, display);
	}

	@Override
	public @NotNull Component word(@NotNull Recipient recipient, @NotNull Message message) {
		return current.get().word(recipient, message);
	}

	@Override
	public @NotNull Component word(@NotNull Recipient recipient, @NotNull Display display) {
		return current.get().word(recipient, display);
	}

	@Override
	public @NotNull Value value(@NotNull Component text) {
		return current.get().value(text);
	}

	@Override
	public @NotNull Display display(@NotNull Message message) {
		return current.get().display(message);
	}

	@Override
	public void print(@NotNull Banner banner) {
		current.get().print(banner);
	}

	@Override
	public void release(@NotNull SocialismusSender sender) {
		current.get().release(sender);
	}

	@Override
	public void retry(@NotNull SocialismusSender sender) {
		current.get().retry(sender);
	}

	@Override
	public void discard(@NotNull SocialismusSender sender) {
		current.get().discard(sender);
	}

	@Override
	public @NotNull Recipient recipient(@NotNull SocialismusSender sender) {
		return current.get().recipient(sender);
	}

	@Override
	public @NotNull Displays displays() {
		return current.get().displays();
	}

	@Override
	public @NotNull Parts parts() {
		return current.get().parts();
	}
}
