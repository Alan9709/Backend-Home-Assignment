package com.soulside.webhook.application.event;

import java.time.Instant;
import java.util.UUID;

public record MeetingStartedEvent(
		UUID meetingId,
		UUID sessionId,
		String title,
		String roomName,
		Instant createdAt,
		Instant startedAt,
		UUID organizerId,
		String organizerName) {
}
