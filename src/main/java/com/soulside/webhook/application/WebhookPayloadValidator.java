package com.soulside.webhook.application;

import org.springframework.stereotype.Component;

import com.soulside.webhook.api.WebhookValidationException;
import com.soulside.webhook.api.dto.MeetingPayload;
import com.soulside.webhook.api.dto.PersonPayload;
import com.soulside.webhook.api.dto.TranscriptData;
import com.soulside.webhook.api.dto.WebhookRequest;

@Component
public class WebhookPayloadValidator {

	public WebhookEventType validate(WebhookRequest request) {
		String event = request.event();
		WebhookEventType type = WebhookEventType.fromWireValue(event)
				.orElseThrow(() -> new WebhookValidationException(event, "event", "Unknown event type"));

		switch (type) {
			case MEETING_STARTED -> requireStarted(request);
			case MEETING_TRANSCRIPT -> requireTranscript(request);
			case MEETING_ENDED -> requireEnded(request);
		}
		return type;
	}

	private void requireStarted(WebhookRequest request) {
		MeetingPayload meeting = request.meeting();
		requireText(request.event(), "meeting.title", meeting.title());
		if (meeting.startedAt() == null) {
			throw new WebhookValidationException(request.event(), "meeting.startedAt", "startedAt is required");
		}
		requirePerson(request.event(), "meeting.organizedBy", meeting.organizedBy());
	}

	private void requireTranscript(WebhookRequest request) {
		TranscriptData data = request.data();
		if (data == null) {
			throw new WebhookValidationException(request.event(), "data", "data is required");
		}
		if (data.transcriptId() == null) {
			throw new WebhookValidationException(request.event(), "data.transcriptId", "transcriptId is required");
		}
		if (data.sequenceNumber() == null || data.sequenceNumber() < 1) {
			throw new WebhookValidationException(request.event(), "data.sequenceNumber", "sequenceNumber must be >= 1");
		}
		requireText(request.event(), "data.content", data.content());
		requirePerson(request.event(), "data.speaker", data.speaker());
		if (data.startOffset() == null) {
			throw new WebhookValidationException(request.event(), "data.startOffset", "startOffset is required");
		}
		if (data.endOffset() == null) {
			throw new WebhookValidationException(request.event(), "data.endOffset", "endOffset is required");
		}
	}

	private void requireEnded(WebhookRequest request) {
		if (request.meeting().endedAt() == null) {
			throw new WebhookValidationException(request.event(), "meeting.endedAt", "endedAt is required");
		}
	}

	private void requirePerson(String event, String field, PersonPayload person) {
		if (person == null || person.id() == null || person.name() == null || person.name().isBlank()) {
			throw new WebhookValidationException(event, field, field + " is required");
		}
	}

	private void requireText(String event, String field, String value) {
		if (value == null || value.isBlank()) {
			throw new WebhookValidationException(event, field, field + " is required");
		}
	}
}
