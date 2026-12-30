package me.whereareiam.socialismus.platform.neoforge.message;

import me.whereareiam.socialismus.platform.neoforge.GameNames;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

/**
 * Optional clientbound payload sent to clients with Socialismus's client companion so they can remove specific chat
 * messages by id without clearing chat and replaying history.
 */
public record RetractChatPayload(int[] messageIds) implements CustomPacketPayload {
	public static final Type<RetractChatPayload> TYPE = GameNames.payloadType("socialismus", "retract_chat");

	public static final StreamCodec<FriendlyByteBuf, RetractChatPayload> CODEC = StreamCodec.of(
			(buf, payload) -> buf.writeVarIntArray(payload.messageIds),
			buf -> new RetractChatPayload(buf.readVarIntArray())
	);

	@Override
	public @NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
