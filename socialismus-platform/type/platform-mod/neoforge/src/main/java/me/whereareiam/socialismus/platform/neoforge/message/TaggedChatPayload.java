package me.whereareiam.socialismus.platform.neoforge.message;

import me.whereareiam.socialismus.platform.neoforge.GameNames;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.NotNull;

/**
 * Optional clientbound payload sending a Socialismus chat message tagged with its history id so a client companion
 * mod can later delete just that line via {@link RetractChatPayload}.
 */
public record TaggedChatPayload(int messageId, Component message) implements CustomPacketPayload {
	public static final Type<TaggedChatPayload> TYPE = GameNames.payloadType("socialismus", "chat_message");

	public static final StreamCodec<RegistryFriendlyByteBuf, TaggedChatPayload> CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, TaggedChatPayload::messageId,
			ComponentSerialization.TRUSTED_STREAM_CODEC, TaggedChatPayload::message,
			TaggedChatPayload::new
	);

	@Override
	public @NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
