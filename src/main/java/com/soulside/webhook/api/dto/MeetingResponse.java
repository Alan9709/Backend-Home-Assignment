package com.soulside.webhook.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MeetingResponse(
		UUID id,
		String title,
		String roomName,
		Instant createdAt,
		Instant updatedAt,
		PersonPayload organizedBy,
		List<SessionSummaryResponse> sessions) {
}
