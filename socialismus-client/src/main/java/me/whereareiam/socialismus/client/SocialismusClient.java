package me.whereareiam.socialismus.client;

import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Optional NeoForge client companion for Socialismus. Receives tagged chat messages and removes retracted lines
 * directly via {@link net.minecraft.client.gui.components.ChatComponent#deleteMessage(MessageSignature)}.
 */
@Mod(value = "socialismus_client", dist = Dist.CLIENT)
public final class SocialismusClient {
	private static final int MAX_TRACKED = 512;

	private final Map<Integer, MessageSignature> signatures = new LinkedHashMap<>(64, 0.75F, false) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Integer, MessageSignature> eldest) {
			return size() > MAX_TRACKED;
		}
	};

	public SocialismusClient(IEventBus modBus) {
		modBus.addListener(RegisterPayloadHandlersEvent.class, this::registerPayloads);
	}

	private void registerPayloads(RegisterPayloadHandlersEvent event) {
		event.registrar("1").optional()
				.playToClient(TaggedChatPayload.TYPE, TaggedChatPayload.CODEC, (payload, context) ->
						context.enqueueWork(() -> showMessage(payload.messageId(), payload.message())))
				.playToClient(RetractChatPayload.TYPE, RetractChatPayload.CODEC, (payload, context) ->
						context.enqueueWork(() -> retractMessages(payload.messageIds())));
	}

	private void showMessage(int messageId, Component message) {
		MessageSignature signature = signatureOf(messageId);
		synchronized (signatures) {
			signatures.put(messageId, signature);
		}
		Minecraft.getInstance().gui.getChat().addMessage(message, signature, GuiMessageTag.system());
	}

	private void retractMessages(int[] messageIds) {
		Minecraft minecraft = Minecraft.getInstance();
		for (int id : messageIds) {
			MessageSignature signature;
			synchronized (signatures) {
				signature = signatures.remove(id);
			}
			if (signature != null) {
				minecraft.gui.getChat().deleteMessage(signature);
			}
		}
	}

	private static MessageSignature signatureOf(int messageId) {
		byte[] bytes = new byte[256];
		ByteBuffer.wrap(bytes).putInt(messageId);
		return new MessageSignature(bytes);
	}

	public record TaggedChatPayload(int messageId, Component message) implements CustomPacketPayload {
		public static final Type<TaggedChatPayload> TYPE =
				new Type<>(ResourceLocation.fromNamespaceAndPath("socialismus", "chat_message"));

		public static final StreamCodec<RegistryFriendlyByteBuf, TaggedChatPayload> CODEC = StreamCodec.composite(
				ByteBufCodecs.VAR_INT, TaggedChatPayload::messageId,
				ComponentSerialization.TRUSTED_STREAM_CODEC, TaggedChatPayload::message,
				TaggedChatPayload::new
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record RetractChatPayload(int[] messageIds) implements CustomPacketPayload {
		public static final Type<RetractChatPayload> TYPE =
				new Type<>(ResourceLocation.fromNamespaceAndPath("socialismus", "retract_chat"));

		public static final StreamCodec<FriendlyByteBuf, RetractChatPayload> CODEC = StreamCodec.of(
				(buf, payload) -> buf.writeVarIntArray(payload.messageIds),
				buf -> new RetractChatPayload(buf.readVarIntArray())
		);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
