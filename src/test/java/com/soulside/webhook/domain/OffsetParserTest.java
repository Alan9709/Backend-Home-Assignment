package com.soulside.webhook.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class OffsetParserTest {

	@Test
	void parsesIntegerSeconds() {
		assertThat(OffsetParser.toMillis(34)).isEqualTo(34_000L);
	}

	@Test
	void parsesNumericStringSeconds() {
		assertThat(OffsetParser.toMillis("34")).isEqualTo(34_000L);
		assertThat(OffsetParser.toMillis("34.5")).isEqualTo(34_500L);
		assertThat(OffsetParser.toMillis((Object) 34)).isEqualTo(34_000L);
		assertThat(OffsetParser.toMillis((Object) "00:00:02.100")).isEqualTo(2_100L);
	}

	@Test
	void parsesClockOffsetFromSimulationScript() {
		assertThat(OffsetParser.toMillis("00:00:02.100")).isEqualTo(2_100L);
		assertThat(OffsetParser.toMillis("00:00:05.800")).isEqualTo(5_800L);
		assertThat(OffsetParser.toMillis("00:00:09.400")).isEqualTo(9_400L);
	}

	@Test
	void rejectsBlankAndUnknownFormats() {
		assertThatThrownBy(() -> OffsetParser.toMillis(" "))
				.isInstanceOf(OffsetParseException.class);
		assertThatThrownBy(() -> OffsetParser.toMillis("8:05 AM"))
				.isInstanceOf(OffsetParseException.class);
	}
}
