package com.soulside.webhook.api;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soulside.webhook.api.dto.MeetingResponse;
import com.soulside.webhook.api.dto.TranscriptResponse;
import com.soulside.webhook.application.MeetingQueryService;

@RestController
@RequestMapping("/api/meetings")
public class MeetingController {

	private final MeetingQueryService meetings;

	public MeetingController(MeetingQueryService meetings) {
		this.meetings = meetings;
	}

	@GetMapping("/{meetingId}")
	public MeetingResponse getMeeting(@PathVariable UUID meetingId) {
		return meetings.getMeeting(meetingId);
	}

	@GetMapping("/{meetingId}/sessions/{sessionId}/transcript")
	public TranscriptResponse getTranscript(@PathVariable UUID meetingId, @PathVariable UUID sessionId) {
		return meetings.getTranscript(meetingId, sessionId);
	}
}
