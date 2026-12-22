package me.whereareiam.socialismus.platform.neoforge.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.whereareiam.socialismus.platform.neoforge.message.ConnectionMessages;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Asks Socialismus before the game tells everyone that a player left.
 */
@Mixin(ServerGamePacketListenerImpl.class)
abstract class PlayerConnectionMixin {
	@WrapWithCondition(
			method = "removePlayerFromWorld",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;broadcastSystemMessage(Lnet/minecraft/network/chat/Component;Z)V")
	)
	private boolean socialismus$showsQuit(PlayerList players, Component message, boolean overlay) {
		return ConnectionMessages.showsQuit();
	}
}
