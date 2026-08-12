package com.soulside.webhook.application;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soulside.webhook.api.ResourceNotFoundException;
import com.soulside.webhook.api.dto.MeetingResponse;
import com.soulside.webhook.api.dto.PersonPayload;
import com.soulside.webhook.api.dto.SessionSummaryResponse;
import com.soulside.webhook.api.dto.TranscriptResponse;
import com.soulside.webhook.api.dto.TranscriptSegmentResponse;
import com.soulside.webhook.domain.Meeting;
import com.soulside.webhook.domain.OffsetFormatter;
import com.soulside.webhook.domain.PersonRef;
import com.soulside.webhook.domain.Session;
import com.soulside.webhook.domain.TranscriptSegment;
import com.soulside.webhook.infrastructure.MeetingRepository;
import com.soulside.webhook.infrastructure.SessionRepository;
import com.soulside.webhook.infrastructure.TranscriptSegmentRepository;

@Service
@Transactional(readOnly = true)
public class MeetingQueryService {

	private final MeetingRepository meetings;
	private final SessionRepository sessions;
	private final TranscriptSegmentRepository segments;

	public MeetingQueryService(
			MeetingRepository meetings,
			SessionRepository sessions,
			TranscriptSegmentRepository segments) {
		this.meetings = meetings;
		this.sessions = sessions;
		this.segments = segments;
	}

	public MeetingResponse getMeeting(UUID meetingId) {
		Meeting meeting = meetings.findById(meetingId)
				.orElseThrow(() -> new ResourceNotFoundException("Meeting not found"));
		List<SessionSummaryResponse> sessionSummaries = sessions.findByMeeting_IdOrderByStartedAtAsc(meetingId)
				.stream()
				.map(this::toSummary)
				.toList();
		return new MeetingResponse(
				meeting.getId(),
				meeting.getTitle(),
				meeting.getRoomName(),
				meeting.getCreatedAt(),
				meeting.getUpdatedAt(),
				toPerson(meeting.getOrganizer()),
				sessionSummaries);
	}

	public TranscriptResponse getTranscript(UUID meetingId, UUID sessionId) {
		if (!meetings.existsById(meetingId)) {
			throw new ResourceNotFoundException("Meeting not found");
		}
		Session session = sessions.findById(sessionId)
				.orElseThrow(() -> new ResourceNotFoundException("Session not found"));
		if (!session.getMeeting().getId().equals(meetingId)) {
			throw new ResourceNotFoundException("Session not found");
		}

		List<TranscriptSegment> rows = segments.findBySession_IdOrderBySequenceNumberAsc(sessionId);
		List<TranscriptSegmentResponse> segmentResponses = rows.stream().map(this::toSegment).toList();
		String fullText = rows.stream()
				.map(this::line)
				.collect(Collectors.joining("\n"));

		return new TranscriptResponse(
				meetingId,
				session.getId(),
				session.getStatus().name(),
				session.getStartedAt(),
				session.getEndedAt(),
				session.getEndReason(),
				segmentResponses,
				fullText);
	}

	private SessionSummaryResponse toSummary(Session session) {
		return new SessionSummaryResponse(
				session.getId(),
				session.getStatus().name(),
				session.getStartedAt(),
				session.getEndedAt(),
				session.getEndReason(),
				segments.countBySession_Id(session.getId()));
	}

	private TranscriptSegmentResponse toSegment(TranscriptSegment segment) {
		return new TranscriptSegmentResponse(
				segment.getId(),
				segment.getSequenceNumber(),
				toPerson(segment.getSpeaker()),
				segment.getContent(),
				segment.getStartOffsetMs(),
				segment.getEndOffsetMs(),
				OffsetFormatter.toClock(segment.getStartOffsetMs()),
				OffsetFormatter.toClock(segment.getEndOffsetMs()),
				segment.getLanguage());
	}

	private String line(TranscriptSegment segment) {
		String speaker = segment.getSpeaker() == null || segment.getSpeaker().getName() == null
				? "Unknown"
				: segment.getSpeaker().getName();
		return speaker + ": " + segment.getContent();
	}

	private PersonPayload toPerson(PersonRef ref) {
		if (ref == null) {
			return null;
		}
		return new PersonPayload(ref.getId(), ref.getName());
	}
}
