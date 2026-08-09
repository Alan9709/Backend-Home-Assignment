package com.soulside.webhook.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "meeting_session")
public class Session {

	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "meeting_id", nullable = false)
	private Meeting meeting;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, length = 16)
	private SessionStatus status;

	@Column(name = "started_at")
	private Instant startedAt;

	@Column(name = "ended_at")
	private Instant endedAt;

	@Column(name = "end_reason", length = 64)
	private String endReason;

	protected Session() {
	}

	public Session(UUID id, Meeting meeting, SessionStatus status, Instant startedAt) {
		this.id = id;
		this.meeting = meeting;
		this.status = status;
		this.startedAt = startedAt;
	}

	public UUID getId() {
		return id;
	}

	public Meeting getMeeting() {
		return meeting;
	}

	public SessionStatus getStatus() {
		return status;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public Instant getEndedAt() {
		return endedAt;
	}

	public String getEndReason() {
		return endReason;
	}

	public void markEnded(Instant endedAt, String reason) {
		this.status = SessionStatus.ENDED;
		this.endedAt = endedAt;
		this.endReason = reason;
	}

	public void fillStartedAtIfMissing(Instant startedAt) {
		if (this.startedAt == null && startedAt != null) {
			this.startedAt = startedAt;
		}
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Session session)) {
			return false;
		}
		return id != null && id.equals(session.id);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
