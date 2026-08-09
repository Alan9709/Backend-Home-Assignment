package com.soulside.webhook.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OffsetFormatterTest {

	@Test
	void formatsSimulationOffsets() {
		assertThat(OffsetFormatter.toClock(2_100L)).isEqualTo("00:00:02.100");
		assertThat(OffsetFormatter.toClock(5_800L)).isEqualTo("00:00:05.800");
		assertThat(OffsetFormatter.toClock(34_000L)).isEqualTo("00:00:34.000");
	}
}
