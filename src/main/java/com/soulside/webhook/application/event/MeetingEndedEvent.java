package com.soulside.webhook.application.event;

import java.time.Instant;
import java.util.UUID;

public record MeetingEndedEvent(
		UUID meetingId,
		UUID sessionId,
		String title,
		Instant createdAt,
		Instant startedAt,
		Instant endedAt,
		UUID organizerId,
		String organizerName,
		String reason) {
}
