package me.whereareiam.socialismus.module.chatter.network;

import me.whereareiam.socialismus.logging.Logger;
import me.whereareiam.socialismus.logging.LoggingHelper;
import me.whereareiam.socialismus.model.chat.message.FormattedChatMessage;
import me.whereareiam.socialismus.model.player.SocialismusPlayer;
import me.whereareiam.socialismus.module.chatter.api.model.AnswerRule;
import me.whereareiam.socialismus.module.chatter.common.answer.Answer;
import me.whereareiam.socialismus.module.chatter.common.answer.AnswerDelivery;
import me.whereareiam.socialismus.module.chatter.common.rule.ChatterRules;
import me.whereareiam.socialismus.module.network.api.model.NetworkNode;
import me.whereareiam.socialismus.module.network.api.model.NodeId;
import me.whereareiam.socialismus.module.network.api.type.NodeRole;
import me.whereareiam.socialismus.module.network.common.DefaultNetworkService;
import me.whereareiam.socialismus.module.network.common.replication.DefaultReplicationSystem;
import me.whereareiam.socialismus.module.network.testing.InMemoryHub;
import me.whereareiam.socialismus.module.network.testing.JsonSerialization;
import me.whereareiam.socialismus.module.network.testing.MutableClock;
import me.whereareiam.socialismus.service.container.ChatHistoryContainerService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Answers on other nodes of an in-memory network, each node with its own rules.
 */
class NetworkAnswersTest {
	private static final int QUESTION = 7;

	private final InMemoryHub hub = new InMemoryHub();
	private final MutableClock clock = new MutableClock();
	private final SocialismusPlayer bob = mock(SocialismusPlayer.class);
	private final Answer answer = new Answer(AnswerRule.builder().id("ip").build(), "Alice", "play.example.com");

	@BeforeAll
	static void initLogger() {
		Logger.init(mock(LoggingHelper.class));
	}

	@Test
	void theReadersOfTheQuestionSeeTheAnswerInTheWordsOfTheirOwnNode_AndNoCommandRunsThere() {
		Side lobby = side("lobby");
		Side survival = side("survival");
		AnswerRule own = AnswerRule.builder().id("ip").priority(3).build();
		survival.knows(own);
		survival.received(QUESTION, bob);

		lobby.answers.publish(QUESTION, answer);

		ArgumentCaptor<Answer> shown = ArgumentCaptor.forClass(Answer.class);
		verify(survival.delivery).show(shown.capture(), eq(List.of(bob)));
		assertSame(own, shown.getValue().getRule());
		assertEquals("Alice", shown.getValue().getAsker());
		assertEquals("play.example.com", shown.getValue().getText());
		verify(survival.delivery, never()).runCommands(any());
		verify(lobby.delivery, never()).show(any(), any());
	}

	@Test
	void aNodeThatMissesTheQuestionOrTheRuleShowsNothing() {
		Side lobby = side("lobby");
		Side withoutQuestion = side("survival");
		withoutQuestion.knows(answer.getRule());
		Side withoutRule = side("creative");
		withoutRule.received(QUESTION, bob);

		lobby.answers.publish(QUESTION, answer);

		verify(withoutQuestion.delivery, never()).show(any(), any());
		verify(withoutRule.delivery, never()).show(any(), any());
	}

	@Test
	void aNodeThatLeftShowsNothing() {
		Side lobby = side("lobby");
		Side survival = side("survival");
		survival.knows(answer.getRule());
		survival.received(QUESTION, bob);
		survival.answers.close();

		lobby.answers.publish(QUESTION, answer);

		verify(survival.delivery, never()).show(any(), any());
	}

	private Side side(String name) {
		NodeId id = NodeId.of(name);
		DefaultReplicationSystem replication = new DefaultReplicationSystem(id, clock, new JsonSerialization(), Runnable::run);
		DefaultNetworkService network = new DefaultNetworkService(replication,
				NetworkNode.builder().id(id).role(NodeRole.SERVER).version("dev").build(), Duration.ofSeconds(15));
		network.attach(hub.transport(name), null);

		ChatterRules rules = mock(ChatterRules.class);
		when(rules.rule(anyString())).thenReturn(Optional.empty());
		AnswerDelivery delivery = mock(AnswerDelivery.class);
		ChatHistoryContainerService history = mock(ChatHistoryContainerService.class);
		when(history.getMessage(anyInt())).thenReturn(Optional.empty());

		return new Side(new NetworkAnswers(network, rules, delivery, history), rules, delivery, history);
	}

	private record Side(NetworkAnswers answers, ChatterRules rules, AnswerDelivery delivery, ChatHistoryContainerService history) {
		private void knows(AnswerRule rule) {
			when(rules.rule(rule.getId())).thenReturn(Optional.of(rule));
		}

		private void received(int message, SocialismusPlayer reader) {
			when(history.getMessage(message)).thenReturn(Optional.of(FormattedChatMessage.builder()
					.id(message)
					.recipients(List.of(reader))
					.build()));
		}
	}
}
