# Meeting Webhook Service

Soulside take-home. Ingest `meeting.started` / `meeting.transcript` / `meeting.ended`, persist async, return an ordered transcript.

## Run

JDK 21. Wrapper fetches Maven on first use.

```bash
./mvnw test
./mvnw spring-boot:run
```

Windows: `.\mvnw.cmd test` then `.\mvnw.cmd spring-boot:run`.

```bash
./scripts/simulate_meeting.sh          # or .\scripts\simulate_meeting.ps1
curl -s localhost:8080/api/meetings/50c8940e-1b97-402a-97d6-2708b7feca41
curl -s localhost:8080/api/meetings/50c8940e-1b97-402a-97d6-2708b7feca41/sessions/05e57591-d89e-45c9-ae44-08dc1eaad0e0/transcript
```

`POST /api/webhooks` → `202` after validate + publish (or `400` Problem Details). Persistence is async, so a GET right after ACK can lag; tests poll, scripts sleep 1s.

H2 console: http://localhost:8080/h2-console — JDBC `jdbc:h2:mem:meetings`, user `sa`, empty password.

More payloads: `scripts/edge_cases.*` and `http/webhooks.http`.

## Design

The webhook `meeting` blob is a DTO. We split it:

- **Meeting** — room, reused across occurrences
- **Session** — one call (`sessionId`), `LIVE` or `ENDED`. Table is `meeting_session` (H2 treats `SESSION` as a keyword)
- **TranscriptSegment** — one chunk, ordered by `sequenceNumber` on read

HTTP thread does not write rows. Spring events + `@Async` (pool 4–8, queue 500, `CallerRunsPolicy`). Kafka would be the same event types behind an outbox; not in this repo.

Writes use `REQUIRES_NEW`. Catching a unique-constraint miss in the same `@Transactional` method marks it rollback-only and concurrent workers drop chunks.

## Assumptions (brief is inconsistent)

- Offsets: JSON `34`, `"34"`, and `00:00:02.100` all parse to milliseconds.
- Sample `meeting.ended` `sessionId` (`...58dc...`) does not match `started` (`...08dc...`). Treated as a typo. We always key by the `sessionId` on **that** payload. Scripts use the sim-script IDs.
- `meeting.status` is ignored. `meeting.ended` sets `ENDED` even if the payload still says `LIVE`.
- Both `GET /api/meetings/{id}` (sim script) and `GET .../sessions/{sessionId}/transcript` exist.
- `reason` and `language` are stored even though the domain table in the brief omits them.

## Edge cases

| What | What we do |
|---|---|
| Same `transcriptId` twice | First row wins |
| Same `(sessionId, sequenceNumber)`, different id | Second insert ignored |
| Chunks out of order | Store as-is; GET sorts |
| Transcript after `ended` | Keep it, log a warning |
| `ended` with no `started` | Create session already `ENDED` |
| `started` after `ENDED` | Stay `ENDED` |
| Two LIVE sessions, one meeting | Fine — partition is `sessionId` |
| Transcript for unknown session | Stub meeting + LIVE session so the chunk is not dropped |
| Unknown event / missing `data` or `endedAt` | `400` |

## Stack

Java 21, Spring Boot 4.1, Flyway, H2 (Postgres mode), `ddl-auto=validate`. Payload UUIDs are PKs. Organizer is an embeddable, not a User table.

`api` / `application` / `domain` / `infrastructure`. Tests live in `MeetingApiTest` and `WebhookControllerTest`.
