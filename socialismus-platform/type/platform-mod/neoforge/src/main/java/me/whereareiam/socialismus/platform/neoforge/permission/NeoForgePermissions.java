package me.whereareiam.socialismus.platform.neoforge.permission;

import com.google.inject.Inject;
import com.google.inject.Provider;
import com.google.inject.Singleton;
import lombok.RequiredArgsConstructor;
import me.whereareiam.socialismus.common.condition.NamedPermissions;
import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.model.CommandDefinition;
import me.whereareiam.socialismus.platform.neoforge.GameNames;
import me.whereareiam.socialismus.service.CommandService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Asks NeoForge for the permissions Socialismus's files name. NeoForge answers only permissions registered while the
 * server starts, so every one the commands and conditions name is registered then, and whichever permission mod the
 * server runs decides it; without one, operators have it. A permission a reload adds is not known to NeoForge until the
 * next start, so until then operators have it.
 */
@Singleton
@RequiredArgsConstructor(onConstructor_ = @Inject)
public final class NeoForgePermissions {
	private final Provider<CommandService> commands;
	private final NamedPermissions named;

	private final Map<String, PermissionNode<Boolean>> nodes = new ConcurrentHashMap<>();
	private final Set<String> unknown = ConcurrentHashMap.newKeySet();

	/**
	 * Registers every permission the commands and conditions name.
	 *
	 * @param event NeoForge's call for permissions
	 */
	public void register(@NotNull PermissionGatherEvent.Nodes event) {
		Set<String> names = new TreeSet<>(named.names());
		commands.get().getRegisteredDefinitions().values().stream().map(CommandDefinition::getPermission).forEach(names::add);
		// Another mod may have registered one of them already; NeoForge refuses a name twice.
		event.getNodes().stream().map(PermissionNode::getNodeName).forEach(names::remove);

		for (String name : names) {
			// NeoForge writes a permission as an owner and a name, joined by a dot.
			int dot = name.indexOf('.');
			if (dot <= 0 || dot == name.length() - 1) continue;

			PermissionNode<Boolean> node = new PermissionNode<>(name.substring(0, dot), name.substring(dot + 1), PermissionTypes.BOOLEAN,
					(player, uniqueId, context) -> player != null && GameNames.isOperator(player));
			event.addNodes(node);
			nodes.put(name, node);
		}
	}

	/**
	 * Tells whether a player has a permission.
	 *
	 * @param player     the player
	 * @param permission the permission
	 * @return whether they have it
	 */
	public boolean has(@NotNull ServerPlayer player, @NotNull String permission) {
		if (permission.isEmpty()) return true;

		PermissionNode<Boolean> node = nodes.computeIfAbsent(permission, NeoForgePermissions::registered);
		if (node != null) return PermissionAPI.getPermission(player, node);

		if (unknown.add(permission))
			Logger.warn("NeoForge does not know the permission " + permission + " until the server restarts; until then operators have it");

		return GameNames.isOperator(player);
	}

	// The permission another mod registered under this name.
	@SuppressWarnings("unchecked")
	private static PermissionNode<Boolean> registered(String permission) {
		return PermissionAPI.getRegisteredNodes().stream()
				.filter(node -> node.getNodeName().equals(permission) && node.getType() == PermissionTypes.BOOLEAN)
				.map(node -> (PermissionNode<Boolean>) node)
				.findFirst()
				.orElse(null);
	}
}
