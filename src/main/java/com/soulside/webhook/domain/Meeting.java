package com.soulside.webhook.domain;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "meeting")
public class Meeting {

	@Id
	@Column(name = "id", nullable = false)
	private UUID id;

	@Column(name = "title")
	private String title;

	@Column(name = "room_name")
	private String roomName;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@Embedded
	@AttributeOverride(name = "id", column = @Column(name = "organizer_id"))
	@AttributeOverride(name = "name", column = @Column(name = "organizer_name"))
	private PersonRef organizer;

	protected Meeting() {
	}

	public Meeting(UUID id, String title, String roomName, Instant createdAt, Instant updatedAt, PersonRef organizer) {
		this.id = id;
		this.title = title;
		this.roomName = roomName;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
		this.organizer = organizer;
	}

	public UUID getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public String getRoomName() {
		return roomName;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public PersonRef getOrganizer() {
		return organizer;
	}

	public void applyDetails(String title, String roomName, PersonRef organizer, Instant updatedAt) {
		if (title != null) {
			this.title = title;
		}
		if (roomName != null) {
			this.roomName = roomName;
		}
		if (organizer != null) {
			this.organizer = organizer;
		}
		this.updatedAt = updatedAt;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Meeting meeting)) {
			return false;
		}
		return id != null && id.equals(meeting.id);
	}

	@Override
	public int hashCode() {
		return getClass().hashCode();
	}
}
