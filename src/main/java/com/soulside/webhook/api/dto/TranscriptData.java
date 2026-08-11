package com.soulside.webhook.api.dto;

import java.util.UUID;

public record TranscriptData(
		UUID transcriptId,
		Integer sequenceNumber,
		PersonPayload speaker,
		String content,
		Object startOffset,
		Object endOffset,
		String language) {
}
