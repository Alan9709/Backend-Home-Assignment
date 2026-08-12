package com.soulside.webhook.api.dto;

import java.time.Instant;
import java.util.UUID;

public record SessionSummaryResponse(
		UUID sessionId,
		String status,
		Instant startedAt,
		Instant endedAt,
		String endReason,
		long segmentCount) {
}
