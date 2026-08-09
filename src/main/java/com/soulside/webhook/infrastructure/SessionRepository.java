package com.soulside.webhook.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.soulside.webhook.domain.Session;

public interface SessionRepository extends JpaRepository<Session, UUID> {

	List<Session> findByMeeting_IdOrderByStartedAtAsc(UUID meetingId);
}
