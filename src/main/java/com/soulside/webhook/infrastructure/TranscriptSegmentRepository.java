package com.soulside.webhook.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.soulside.webhook.domain.TranscriptSegment;

public interface TranscriptSegmentRepository extends JpaRepository<TranscriptSegment, UUID> {

	List<TranscriptSegment> findBySession_IdOrderBySequenceNumberAsc(UUID sessionId);

	long countBySession_Id(UUID sessionId);
}
