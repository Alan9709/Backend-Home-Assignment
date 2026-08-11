package com.soulside.webhook.api.dto;

import java.time.Instant;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public record MeetingPayload(
		@NotNull UUID id,
		@NotNull UUID sessionId,
		String title,
		String roomName,
		Instant createdAt,
		Instant startedAt,
		Instant endedAt,
		@Valid PersonPayload organizedBy) {
}
