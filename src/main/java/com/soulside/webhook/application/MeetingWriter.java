package com.soulside.webhook.application;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import com.soulside.webhook.domain.Meeting;
import com.soulside.webhook.domain.PersonRef;
import com.soulside.webhook.domain.Session;
import com.soulside.webhook.domain.SessionStatus;
import com.soulside.webhook.domain.TranscriptSegment;
import com.soulside.webhook.infrastructure.MeetingRepository;
import com.soulside.webhook.infrastructure.SessionRepository;
import com.soulside.webhook.infrastructure.TranscriptSegmentRepository;

/**
 * Writes that may collide under concurrent webhooks run in {@code REQUIRES_NEW}
 * transactions so a unique-constraint miss does not mark the caller rollback-only.
 */
@Component
public class MeetingWriter {

	private static final Logger log = LoggerFactory.getLogger(MeetingWriter.class);

	private final MeetingRepository meetings;
	private final SessionRepository sessions;
	private final TranscriptSegmentRepository segments;
	private final TransactionTemplate requiresNew;

	public MeetingWriter(
			MeetingRepository meetings,
			SessionRepository sessions,
			TranscriptSegmentRepository segments,
			PlatformTransactionManager transactionManager) {
		this.meetings = meetings;
		this.sessions = sessions;
		this.segments = segments;
		this.requiresNew = new TransactionTemplate(transactionManager);
		this.requiresNew.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
	}

	public Meeting upsertMeeting(
			UUID meetingId,
			String title,
			String roomName,
			Instant createdAt,
			UUID organizerId,
			String organizerName,
			Instant now) {
		PersonRef organizer = person(organizerId, organizerName);
		try {
			return requiresNew.execute(tx -> saveMeeting(meetingId, title, roomName, createdAt, organizer, now));
		}
		catch (DataIntegrityViolationException ex) {
			return requiresNew.execute(tx -> {
				Meeting existing = meetings.findById(meetingId).orElseThrow();
				existing.applyDetails(title, roomName, organizer, now);
				return existing;
			});
		}
	}

	public Session getOrCreateSession(UUID sessionId, UUID meetingId, SessionStatus sessionStatus, Instant startedAt) {
		try {
			return requiresNew.execute(tx -> sessions.findById(sessionId).orElseGet(() -> sessions.saveAndFlush(
					new Session(sessionId, meetings.getReferenceById(meetingId), sessionStatus, startedAt))));
		}
		catch (DataIntegrityViolationException ex) {
			log.info("Concurrent session insert for {}, treating as idempotent", sessionId);
			return requiresNew.execute(tx -> sessions.findById(sessionId).orElseThrow());
		}
	}

	public void touchLiveSession(UUID sessionId, Instant startedAt) {
		requiresNew.executeWithoutResult(tx -> sessions.findById(sessionId).ifPresent(session -> {
			if (session.getStatus() == SessionStatus.ENDED) {
				log.warn("Ignoring meeting.started for already ENDED session {}", sessionId);
				return;
			}
			session.fillStartedAtIfMissing(startedAt);
		}));
	}

	public void endSession(UUID sessionId, UUID meetingId, Instant startedAt, Instant endedAt, String reason) {
		try {
			requiresNew.executeWithoutResult(tx -> sessions.findById(sessionId).ifPresentOrElse(session -> {
				session.fillStartedAtIfMissing(startedAt);
				if (session.getStatus() == SessionStatus.ENDED) {
					log.info("Duplicate meeting.ended for session {}, keeping ENDED", sessionId);
					return;
				}
				session.markEnded(endedAt, reason);
			}, () -> {
				log.warn("meeting.ended for never-started session {}, creating ENDED session", sessionId);
				Session created = new Session(sessionId, meetings.getReferenceById(meetingId), SessionStatus.ENDED, startedAt);
				created.markEnded(endedAt, reason);
				sessions.saveAndFlush(created);
			}));
		}
		catch (DataIntegrityViolationException ex) {
			log.info("Concurrent meeting.ended insert for {}, treating as idempotent", sessionId);
			requiresNew.executeWithoutResult(tx -> sessions.findById(sessionId).ifPresent(session -> {
				session.fillStartedAtIfMissing(startedAt);
				if (session.getStatus() != SessionStatus.ENDED) {
					session.markEnded(endedAt, reason);
				}
			}));
		}
	}

	public boolean sessionBelongsTo(UUID sessionId, UUID meetingId) {
		return Boolean.TRUE.equals(requiresNew.execute(tx -> sessions.findById(sessionId)
				.map(session -> session.getMeeting().getId().equals(meetingId))
				.orElse(false)));
	}

	public boolean isEnded(UUID sessionId) {
		return Boolean.TRUE.equals(requiresNew.execute(tx -> sessions.findById(sessionId)
				.map(session -> session.getStatus() == SessionStatus.ENDED)
				.orElse(false)));
	}

	public void insertSegment(
			UUID transcriptId,
			UUID sessionId,
			int sequenceNumber,
			PersonRef speaker,
			String content,
			long startOffsetMs,
			long endOffsetMs,
			String language) {
		if (segments.existsById(transcriptId)) {
			log.info("Duplicate transcriptId {}, ignoring", transcriptId);
			return;
		}
		try {
			requiresNew.executeWithoutResult(tx -> segments.saveAndFlush(new TranscriptSegment(
					transcriptId,
					sessions.getReferenceById(sessionId),
					sequenceNumber,
					speaker,
					content,
					startOffsetMs,
					endOffsetMs,
					language)));
		}
		catch (DataIntegrityViolationException ex) {
			log.warn("Duplicate transcript chunk ignored sessionId={} sequence={}", sessionId, sequenceNumber);
		}
	}

	private Meeting saveMeeting(
			UUID meetingId,
			String title,
			String roomName,
			Instant createdAt,
			PersonRef organizer,
			Instant now) {
		return meetings.findById(meetingId).map(existing -> {
			existing.applyDetails(title, roomName, organizer, now);
			return existing;
		}).orElseGet(() -> meetings.saveAndFlush(new Meeting(
				meetingId,
				title,
				roomName,
				createdAt != null ? createdAt : now,
				now,
				organizer)));
	}

	private PersonRef person(UUID id, String name) {
		if (id == null && (name == null || name.isBlank())) {
			return null;
		}
		return new PersonRef(id, name);
	}
}
