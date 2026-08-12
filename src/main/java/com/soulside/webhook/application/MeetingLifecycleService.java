package com.soulside.webhook.application;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.soulside.webhook.application.event.MeetingEndedEvent;
import com.soulside.webhook.application.event.MeetingStartedEvent;
import com.soulside.webhook.application.event.TranscriptReceivedEvent;
import com.soulside.webhook.domain.Meeting;
import com.soulside.webhook.domain.PersonRef;
import com.soulside.webhook.domain.SessionStatus;

@Service
public class MeetingLifecycleService {

	private static final Logger log = LoggerFactory.getLogger(MeetingLifecycleService.class);

	private final MeetingWriter writer;
	private final Clock clock;

	public MeetingLifecycleService(MeetingWriter writer, Clock clock) {
		this.writer = writer;
		this.clock = clock;
	}

	public void onStarted(MeetingStartedEvent event) {
		Instant now = clock.instant();
		Meeting meeting = writer.upsertMeeting(
				event.meetingId(),
				event.title(),
				event.roomName(),
				event.createdAt(),
				event.organizerId(),
				event.organizerName(),
				now);
		writer.getOrCreateSession(event.sessionId(), meeting.getId(), SessionStatus.LIVE, event.startedAt());
		writer.touchLiveSession(event.sessionId(), event.startedAt());
	}

	public void onTranscript(TranscriptReceivedEvent event) {
		Instant now = clock.instant();
		Meeting meeting = writer.upsertMeeting(event.meetingId(), null, null, now, null, null, now);
		writer.getOrCreateSession(event.sessionId(), meeting.getId(), SessionStatus.LIVE, null);

		if (!writer.sessionBelongsTo(event.sessionId(), event.meetingId())) {
			log.error(
					"Session {} does not belong to meeting {}, ignoring transcript",
					event.sessionId(),
					event.meetingId());
			return;
		}

		if (writer.isEnded(event.sessionId())) {
			log.warn("Accepting transcript after meeting.ended sessionId={}", event.sessionId());
		}

		writer.insertSegment(
				event.transcriptId(),
				event.sessionId(),
				event.sequenceNumber(),
				person(event.speakerId(), event.speakerName()),
				event.content(),
				event.startOffsetMs(),
				event.endOffsetMs(),
				event.language());
	}

	public void onEnded(MeetingEndedEvent event) {
		Instant now = clock.instant();
		Meeting meeting = writer.upsertMeeting(
				event.meetingId(),
				event.title(),
				null,
				event.createdAt(),
				event.organizerId(),
				event.organizerName(),
				now);
		writer.endSession(event.sessionId(), meeting.getId(), event.startedAt(), event.endedAt(), event.reason());
	}

	private PersonRef person(UUID id, String name) {
		if (id == null && (name == null || name.isBlank())) {
			return null;
		}
		return new PersonRef(id, name);
	}
}
