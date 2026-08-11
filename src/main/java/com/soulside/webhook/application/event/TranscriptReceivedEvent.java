package com.soulside.webhook.application.event;

import java.util.UUID;

public record TranscriptReceivedEvent(
		UUID meetingId,
		UUID sessionId,
		UUID transcriptId,
		int sequenceNumber,
		UUID speakerId,
		String speakerName,
		String content,
		long startOffsetMs,
		long endOffsetMs,
		String language) {
}
