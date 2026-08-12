package com.soulside.webhook.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TranscriptResponse(
		UUID meetingId,
		UUID sessionId,
		String status,
		Instant startedAt,
		Instant endedAt,
		String endReason,
		List<TranscriptSegmentResponse> segments,
		String fullText) {
}
