package com.soulside.webhook.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import com.soulside.webhook.api.dto.MeetingPayload;
import com.soulside.webhook.api.dto.PersonPayload;
import com.soulside.webhook.api.dto.TranscriptData;
import com.soulside.webhook.api.dto.WebhookAcceptedResponse;
import com.soulside.webhook.api.dto.WebhookRequest;
import com.soulside.webhook.application.event.MeetingEndedEvent;
import com.soulside.webhook.application.event.MeetingStartedEvent;
import com.soulside.webhook.application.event.TranscriptReceivedEvent;
import com.soulside.webhook.domain.OffsetParser;

@Service
public class WebhookIngressService {

	private static final Logger log = LoggerFactory.getLogger(WebhookIngressService.class);

	private final WebhookPayloadValidator validator;
	private final WebhookEventPublisher publisher;

	public WebhookIngressService(WebhookPayloadValidator validator, WebhookEventPublisher publisher) {
		this.validator = validator;
		this.publisher = publisher;
	}

	public WebhookAcceptedResponse accept(WebhookRequest request) {
		WebhookEventType type = validator.validate(request);
		MeetingPayload meeting = request.meeting();

		MDC.put("event", type.wireValue());
		MDC.put("meetingId", meeting.id().toString());
		MDC.put("sessionId", meeting.sessionId().toString());
		try {
			switch (type) {
				case MEETING_STARTED -> publisher.publish(toStarted(meeting));
				case MEETING_TRANSCRIPT -> publisher.publish(toTranscript(meeting, request.data()));
				case MEETING_ENDED -> publisher.publish(toEnded(meeting, request.reason()));
			}
			log.info("Accepted webhook");
		}
		finally {
			MDC.clear();
		}

		return new WebhookAcceptedResponse("ACCEPTED", type.wireValue(), meeting.sessionId());
	}

	private MeetingStartedEvent toStarted(MeetingPayload meeting) {
		PersonPayload organizer = meeting.organizedBy();
		return new MeetingStartedEvent(
				meeting.id(),
				meeting.sessionId(),
				meeting.title(),
				meeting.roomName(),
				meeting.createdAt(),
				meeting.startedAt(),
				organizer == null ? null : organizer.id(),
				organizer == null ? null : organizer.name());
	}

	private TranscriptReceivedEvent toTranscript(MeetingPayload meeting, TranscriptData data) {
		PersonPayload speaker = data.speaker();
		return new TranscriptReceivedEvent(
				meeting.id(),
				meeting.sessionId(),
				data.transcriptId(),
				data.sequenceNumber(),
				speaker == null ? null : speaker.id(),
				speaker == null ? null : speaker.name(),
				data.content(),
				OffsetParser.toMillis(data.startOffset()),
				OffsetParser.toMillis(data.endOffset()),
				data.language());
	}

	private MeetingEndedEvent toEnded(MeetingPayload meeting, String reason) {
		PersonPayload organizer = meeting.organizedBy();
		return new MeetingEndedEvent(
				meeting.id(),
				meeting.sessionId(),
				meeting.title(),
				meeting.createdAt(),
				meeting.startedAt(),
				meeting.endedAt(),
				organizer == null ? null : organizer.id(),
				organizer == null ? null : organizer.name(),
				reason);
	}
}
