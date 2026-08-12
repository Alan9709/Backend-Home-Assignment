package com.soulside.webhook.api.dto;

import java.util.UUID;

public record TranscriptSegmentResponse(
		UUID transcriptId,
		int sequenceNumber,
		PersonPayload speaker,
		String content,
		long startOffsetMs,
		long endOffsetMs,
		String startOffset,
		String endOffset,
		String language) {
}
