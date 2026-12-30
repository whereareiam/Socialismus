package me.whereareiam.socialismus.platform.neoforge.client;

import me.whereareiam.socialismus.platform.neoforge.message.RetractChatPayload;
import me.whereareiam.socialismus.platform.neoforge.message.TaggedChatPayload;
import net.minecraft.client.GuiMessageTag;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The client side of Socialismus on NeoForge: receives tagged chat messages and removes retracted lines directly via
 * {@link net.minecraft.client.gui.components.ChatComponent#deleteMessage(MessageSignature)}. Uses no server libraries.
 */
@Mod(value = "socialismus", dist = Dist.CLIENT)
public final class SocialismusClient {
	private static final int MAX_TRACKED = 512;

	private final Map<Integer, MessageSignature> signatures = new LinkedHashMap<>(64, 0.75F, false) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Integer, MessageSignature> eldest) {
			return size() > MAX_TRACKED;
		}
	};

	public SocialismusClient(@NotNull IEventBus modBus) {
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
}
