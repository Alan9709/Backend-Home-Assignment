package com.soulside.webhook.infrastructure;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.soulside.webhook.domain.Meeting;

public interface MeetingRepository extends JpaRepository<Meeting, UUID> {
}
