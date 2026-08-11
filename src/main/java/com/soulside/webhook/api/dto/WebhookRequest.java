package com.soulside.webhook.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WebhookRequest(
		@NotBlank String event,
		@NotNull @Valid MeetingPayload meeting,
		@Valid TranscriptData data,
		String reason) {
}
