package me.whereareiam.socialismus.common.chat.worker.base;

import me.whereareiam.conditia.model.Part;
import me.whereareiam.conditia.result.Reason;
import me.whereareiam.conditia.result.Verdict;
import me.whereareiam.socialismus.common.condition.DefaultConditionTexts;
import me.whereareiam.socialismus.common.text.GeneratedChatMessages;
import me.whereareiam.socialismus.common.text.RecordingAudience;
import me.whereareiam.socialismus.common.text.TestTexts;
import me.whereareiam.socialismus.model.chat.Chat;
import me.whereareiam.socialismus.model.condition.ConditionParts;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NobodyNoticeTest {
	private final TestTexts texts = TestTexts.of();
	private final NobodyNotice notice = new NobodyNotice(new DefaultConditionTexts(texts), new GeneratedChatMessages());
	private final RecordingAudience audience = new RecordingAudience();
	private final SocialismusPlayer sender = texts.sending(mock(SocialismusPlayer.class));
	private final Chat chat = Chat.builder().id("local").build();

	NobodyNoticeTest() {
		when(sender.getAudience()).thenReturn(audience);
		when(sender.getUniqueId()).thenReturn(UUID.randomUUID());
	}

	@Test
	void mostCommon_TakesTheLineThatRefusedMost_AndTheEarlierOfTwoThatRefusedAsMany() {
		Verdict.Failed permission = refused("chats.local.reaches[0].permission", Optional.empty());
		Verdict.Failed nearby = refused("chats.local.reaches[1].nearby", Optional.empty());

		assertEquals(Optional.of(nearby), NobodyNotice.mostCommon(List.of(permission, nearby, nearby)));
		assertEquals(Optional.of(permission), NobodyNotice.mostCommon(List.of(nearby, permission)));
		assertEquals(Optional.empty(), NobodyNotice.mostCommon(List.of()));
	}

	@Test
	void tell_FallsBackToChatNobody_WhenNothingWordsTheReason() {
		notice.tell(sender, chat, List.of(refused("chats.local.reaches[0].nearby", Optional.empty())));

		assertEquals(List.of("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | Your message reached nobody."), audience.shown());
	}

	@Test
	void tell_WordsTheReasonOfTheLine() {
		notice.tell(sender, chat, List.of(refused("chats.local.reaches[0].nearby", Optional.of(new Outside("500")))));

		assertEquals(List.of("ꜱᴏᴄɪᴀʟɪꜱᴍᴜꜱ | Your message reached nobody within 500 blocks."), audience.shown());
	}

	private static Verdict.Failed refused(String path, Optional<Reason> reason) {
		return new Verdict.Failed(path, "nearby", List.<Part<?>>of(ConditionParts.RECIPIENT), reason, Map.of());
	}

	private record Outside(String blocks) implements Reason {
		@Override
		public @NotNull Map<String, String> values() {
			return Map.of("blocks", blocks);
		}
	}
}
