package com.soulside.webhook.domain;

import java.util.UUID;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "transcript_segment")
public class TranscriptSegment {

	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "session_id", nullable = false)
	private Session session;

	@Column(name = "sequence_number", nullable = false)
	private int sequenceNumber;

	@Embedded
	@AttributeOverride(name = "id", column = @Column(name = "speaker_id"))
	@AttributeOverride(name = "name", column = @Column(name = "speaker_name"))
	private PersonRef speaker;

	@Column(name = "content", nullable = false, length = 8000)
	private String content;

	@Column(name = "start_offset_ms", nullable = false)
	private long startOffsetMs;

	@Column(name = "end_offset_ms", nullable = false)
	private long endOffsetMs;

	@Column(name = "language", length = 16)
	private String language;

	protected TranscriptSegment() {
	}

	public TranscriptSegment(
			UUID id,
			Session session,
			int sequenceNumber,
			PersonRef speaker,
			String content,
			long startOffsetMs,
			long endOffsetMs,
			String language) {
		this.id = id;
		this.session = session;
		this.sequenceNumber = sequenceNumber;
		this.speaker = speaker;
		this.content = content;
		this.startOffsetMs = startOffsetMs;
		this.endOffsetMs = endOffsetMs;
		this.language = language;
	}

	public UUID getId() {
		return id;
	}

	public Session getSession() {
		return session;
	}

	public int getSequenceNumber() {
		return sequenceNumber;
	}

	public PersonRef getSpeaker() {
		return speaker;
	}

	public String getContent() {
		return content;
	}

	public long getStartOffsetMs() {
		return startOffsetMs;
	}

	public long getEndOffsetMs() {
		return endOffsetMs;
	}

	public String getLanguage() {
		return language;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof TranscriptSegment segment)) {
			return false;
		}
		return id != null && id.equals(segment.id);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
