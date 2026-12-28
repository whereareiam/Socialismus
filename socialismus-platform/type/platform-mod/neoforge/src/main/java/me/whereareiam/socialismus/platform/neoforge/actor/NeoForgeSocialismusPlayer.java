package me.whereareiam.socialismus.platform.neoforge.actor;

import lombok.AccessLevel;
import lombok.Getter;
import me.whereareiam.keystone.Messenger;
import me.whereareiam.keystone.model.Display;
import me.whereareiam.semantica.Message;
import me.whereareiam.semantica.format.adventure.MinecraftLocales;
import me.whereareiam.socialismus.model.position.Position;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.model.sender.SocialismusSender;
import me.whereareiam.socialismus.platform.neoforge.GameNames;
import me.whereareiam.socialismus.platform.neoforge.permission.NeoForgePermissions;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.platform.modcommon.MinecraftServerAudiences;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.protocol.game.ClientboundCustomChatCompletionsPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A player of a NeoForge server. The game makes a player anew when they respawn, so the game's player is looked up by
 * its id each time.
 */
@Getter
public final class NeoForgeSocialismusPlayer extends SocialismusPlayer {
	private final @NotNull CommandSourceStack source;
	@Getter(AccessLevel.NONE)
	private final @NotNull Messenger<SocialismusSender, Component> messenger;
	@Getter(AccessLevel.NONE)
	private final @NotNull NeoForgePermissions permissions;
	@Getter(AccessLevel.NONE)
	private final @NotNull MinecraftServer game;
	// The player as they were when this was made: who stands in while the server's list has them no more, as they leave.
	@Getter(AccessLevel.NONE)
	private final @NotNull ServerPlayer first;

	private volatile @Nullable String location;
	// The name of this server behind a proxy, which a server learns from its network.
	private volatile @Nullable String server;

	NeoForgeSocialismusPlayer(
			@NotNull ServerPlayer player,
			@NotNull CommandSourceStack source,
			@NotNull Messenger<SocialismusSender, Component> messenger,
			@NotNull NeoForgePermissions permissions
	) {
		super(player.getUUID(), player.getScoreboardName());
		this.source = source;
		this.messenger = messenger;
		this.permissions = permissions;
		this.game = source.getServer();
		this.first = player;
		this.location = GameNames.world(player);
	}

	/**
	 * Returns the game's player.
	 *
	 * @return the player as the server has them now
	 */
	public @NotNull ServerPlayer player() {
		ServerPlayer current = game.getPlayerList().getPlayer(getUniqueId());

		return current == null ? first : current;
	}

	@Override
	public void sendMessage(@NotNull Component message) {
		getAudience().sendMessage(message);
	}

	@Override
	public @NotNull Audience getAudience() {
		return MinecraftServerAudiences.of(game).audience(player());
	}

	@Override
	public boolean hasPermission(@NotNull String permission) {
		return permissions.has(player(), permission);
	}

	/**
	 * The language of the player's game client.
	 */
	@Override
	public @NotNull Optional<Locale> getLanguage() {
		return Optional.of(MinecraftLocales.toLocale(player().clientInformation().language())).filter(language -> !language.equals(Locale.ROOT));
	}

	@Override
	public void setLocation(@Nullable String location) {
		this.location = location;
	}

	@Override
	public void setServer(@Nullable String server) {
		this.server = server;
	}

	@Override
	public @NotNull Position getPosition() {
		return position(player().position());
	}

	@Override
	public @NotNull Position getEyePosition() {
		return position(player().getEyePosition());
	}

	@Override
	public boolean isWithinRange(@NotNull SocialismusPlayer other, double range) {
		if (!(other instanceof NeoForgeSocialismusPlayer neoForge)) return false;

		ServerPlayer here = player();
		ServerPlayer there = neoForge.player();

		return here.level() == there.level() && here.distanceToSqr(there) <= range * range;
	}

	@Override
	public void playSound(@NotNull String sound, float volume, float pitch) {
		// Files may name a sound as Bukkit's constants do, such as BLOCK_BELL_USE.
		String name = sound.matches("[A-Z_]+") ? sound.toLowerCase(Locale.ROOT).replace('_', '.') : sound;
		if (!Key.parseable(name)) return;

		getAudience().playSound(Sound.sound(Key.key(name), Sound.Source.MASTER, volume, pitch));
	}

	@Override
	public void send(@NotNull Message message) {
		messenger.send(this, message);
	}

	@Override
	public void send(@NotNull Display display) {
		messenger.send(this, display);
	}

	@Override
	public void setChatCompletions(@NotNull Collection<String> completions) {
		player().connection.send(new ClientboundCustomChatCompletionsPacket(ClientboundCustomChatCompletionsPacket.Action.SET, List.copyOf(completions)));
	}

	private static Position position(Vec3 place) {
		return new Position(place.x, place.y, place.z);
	}
}
