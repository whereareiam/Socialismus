package me.whereareiam.socialismus.integration.statistics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StatisticsLifecycleTest {
	@Test
	void namesItsFastStatsProject() {
		assertTrue(StatisticsLifecycle.FASTSTATS_TOKEN.matches("[a-z0-9]{32}"), "Set the token of Socialismus's project on FastStats");
	}
}
