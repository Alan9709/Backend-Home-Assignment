-- Meeting (room) 1—* Session (occurrence) 1—* TranscriptSegment (chunk).
-- Table "meeting_session" avoids H2 treating SESSION as a keyword.

CREATE TABLE meeting (
    id              UUID PRIMARY KEY,
    title           VARCHAR(255),
    room_name       VARCHAR(255),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    organizer_id    UUID,
    organizer_name  VARCHAR(255)
);

CREATE TABLE meeting_session (
    id              UUID PRIMARY KEY,
    meeting_id      UUID NOT NULL REFERENCES meeting (id),
    status          VARCHAR(16) NOT NULL,
    started_at      TIMESTAMP WITH TIME ZONE,
    ended_at        TIMESTAMP WITH TIME ZONE,
    end_reason      VARCHAR(64),
    CONSTRAINT meeting_session_status_chk CHECK (status IN ('LIVE', 'ENDED'))
);

CREATE INDEX meeting_session_meeting_started_idx
    ON meeting_session (meeting_id, started_at);

CREATE TABLE transcript_segment (
    id                  UUID PRIMARY KEY,
    session_id          UUID NOT NULL REFERENCES meeting_session (id),
    sequence_number     INTEGER NOT NULL,
    speaker_id          UUID,
    speaker_name        VARCHAR(255),
    content             VARCHAR(8000) NOT NULL,
    start_offset_ms     BIGINT NOT NULL,
    end_offset_ms       BIGINT NOT NULL,
    language            VARCHAR(16),
    CONSTRAINT transcript_segment_session_seq_uq UNIQUE (session_id, sequence_number)
);
