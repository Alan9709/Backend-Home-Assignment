package com.soulside.webhook.api;

import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class MeetingApiTest {

	private static final String ORGANIZER_ID = "70c5d391-5bca-4cf3-9907-bec205798adb";
	private static final String BOB_ID = "82d6e402-6cdb-5df4-a018-19ed2fbce1bc";

	@Autowired
	private MockMvc mockMvc;

	@Test
	void happyPathReturnsOrderedTranscript() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 1, ORGANIZER_ID, "Alice Johnson",
				"Alright, let us get started with the Q4 planning.", "00:00:02.100", "00:00:05.200"));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 2, BOB_ID, "Bob Smith",
				"Sure. I have the revenue projections ready to share.", "00:00:05.800", "00:00:08.900"));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 3, ORGANIZER_ID, "Alice Johnson",
				"Great, go ahead and walk us through the numbers.", "00:00:09.400", "00:00:12.600"));
		postWebhook(ended(meetingId, sessionId));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ENDED"))
				.andExpect(jsonPath("$.endReason").value("HOST_ENDED_MEETING"))
				.andExpect(jsonPath("$.segments.length()").value(3))
				.andExpect(jsonPath("$.segments[0].sequenceNumber").value(1))
				.andExpect(jsonPath("$.segments[1].sequenceNumber").value(2))
				.andExpect(jsonPath("$.segments[2].sequenceNumber").value(3))
				.andExpect(jsonPath("$.segments[0].startOffset").value("00:00:02.100"))
				.andExpect(jsonPath("$.fullText").value("""
						Alice Johnson: Alright, let us get started with the Q4 planning.
						Bob Smith: Sure. I have the revenue projections ready to share.
						Alice Johnson: Great, go ahead and walk us through the numbers.""")));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}", meetingId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Q4 Planning Sync"))
				.andExpect(jsonPath("$.sessions.length()").value(1))
				.andExpect(jsonPath("$.sessions[0].status").value("ENDED"))
				.andExpect(jsonPath("$.sessions[0].segmentCount").value(3)));
	}

	@Test
	void duplicateTranscriptIdDoesNotCreateSecondRow() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();
		UUID transcriptId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		String chunk = transcript(meetingId, sessionId, transcriptId, 1, ORGANIZER_ID, "Alice Johnson",
				"Hello", "00:00:01.000", "00:00:02.000");
		postWebhook(chunk);
		postWebhook(chunk);

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(1)));
	}

	@Test
	void outOfOrderChunksAreStoredInSequenceOrder() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 3, ORGANIZER_ID, "Alice Johnson", "three", "3", "4"));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 1, ORGANIZER_ID, "Alice Johnson", "one", "1", "2"));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 2, ORGANIZER_ID, "Alice Johnson", "two", "2", "3"));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(3))
				.andExpect(jsonPath("$.segments[0].content").value("one"))
				.andExpect(jsonPath("$.segments[1].content").value("two"))
				.andExpect(jsonPath("$.segments[2].content").value("three")));
	}

	@Test
	void transcriptAfterEndedIsStillStored() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(ended(meetingId, sessionId));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 1, ORGANIZER_ID, "Alice Johnson",
				"late thought", "00:00:01.000", "00:00:02.000"));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ENDED"))
				.andExpect(jsonPath("$.segments.length()").value(1))
				.andExpect(jsonPath("$.segments[0].content").value("late thought")));
	}

	@Test
	void endedWithoutStartedCreatesEndedSession() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(ended(meetingId, sessionId));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}", meetingId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sessions.length()").value(1))
				.andExpect(jsonPath("$.sessions[0].status").value("ENDED")));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ENDED"))
				.andExpect(jsonPath("$.segments.length()").value(0)));
	}

	@Test
	void concurrentSessionsOnSameMeetingStayPartitioned() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionA = UUID.randomUUID();
		UUID sessionB = UUID.randomUUID();

		postWebhook(started(meetingId, sessionA));
		postWebhook(started(meetingId, sessionB));
		postWebhook(transcript(meetingId, sessionA, UUID.randomUUID(), 1, ORGANIZER_ID, "Alice Johnson",
				"alpha", "1", "2"));
		postWebhook(transcript(meetingId, sessionB, UUID.randomUUID(), 1, BOB_ID, "Bob Smith",
				"bravo", "1", "2"));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionA))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(1))
				.andExpect(jsonPath("$.segments[0].content").value("alpha")));
		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionB))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(1))
				.andExpect(jsonPath("$.segments[0].content").value("bravo")));
		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}", meetingId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sessions.length()").value(2)));
	}

	@Test
	void duplicateStartedDoesNotCreateSecondSession() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(started(meetingId, sessionId));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}", meetingId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.sessions.length()").value(1))
				.andExpect(jsonPath("$.sessions[0].status").value("LIVE")));
	}

	@Test
	void startedAfterEndedDoesNotReopenSession() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(ended(meetingId, sessionId));
		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ENDED")));

		postWebhook(started(meetingId, sessionId));

		await().during(Duration.ofSeconds(1)).atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("ENDED")));
	}

	@Test
	void numericAndClockOffsetsRoundTripOnGet() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(transcriptNumeric(meetingId, sessionId, UUID.randomUUID(), 1, "sample seconds"));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 2, ORGANIZER_ID, "Alice Johnson",
				"clock form", "00:00:02.100", "00:00:05.200"));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(2))
				.andExpect(jsonPath("$.segments[0].startOffsetMs").value(34_000))
				.andExpect(jsonPath("$.segments[0].endOffsetMs").value(41_000))
				.andExpect(jsonPath("$.segments[0].startOffset").value("00:00:34.000"))
				.andExpect(jsonPath("$.segments[1].startOffset").value("00:00:02.100"))
				.andExpect(jsonPath("$.segments[1].startOffsetMs").value(2_100)));
	}

	@Test
	void collidingSequenceNumberKeepsFirstChunk() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();

		postWebhook(started(meetingId, sessionId));
		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 1, ORGANIZER_ID, "Alice Johnson",
				"first", "1", "2"));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(1))
				.andExpect(jsonPath("$.segments[0].content").value("first")));

		postWebhook(transcript(meetingId, sessionId, UUID.randomUUID(), 1, ORGANIZER_ID, "Alice Johnson",
				"second", "1", "2"));

		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, sessionId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.segments.length()").value(1))
				.andExpect(jsonPath("$.segments[0].content").value("first")));
	}

	@Test
	void unknownMeetingAndMismatchedSessionReturn404() throws Exception {
		UUID meetingId = UUID.randomUUID();
		UUID sessionId = UUID.randomUUID();
		postWebhook(started(meetingId, sessionId));
		await().atMost(Duration.ofSeconds(3)).untilAsserted(() -> mockMvc
				.perform(get("/api/meetings/{id}", meetingId))
				.andExpect(status().isOk()));

		mockMvc.perform(get("/api/meetings/{id}", UUID.randomUUID()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.title").value("Resource not found"));

		mockMvc.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", meetingId, UUID.randomUUID()))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/meetings/{id}/sessions/{sid}/transcript", UUID.randomUUID(), sessionId))
				.andExpect(status().isNotFound());
	}

	private void postWebhook(String json) throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content(json))
				.andExpect(status().isAccepted());
	}

	private String started(UUID meetingId, UUID sessionId) {
		return """
				{
				  "event": "meeting.started",
				  "meeting": {
				    "id": "%s",
				    "sessionId": "%s",
				    "title": "Q4 Planning Sync",
				    "roomName": "lcfvaa-absxch",
				    "status": "LIVE",
				    "createdAt": "2024-12-13T06:57:09.736Z",
				    "startedAt": "2024-12-13T06:57:09.736Z",
				    "organizedBy": { "id": "%s", "name": "Alice Johnson" }
				  }
				}
				""".formatted(meetingId, sessionId, ORGANIZER_ID);
	}

	private String ended(UUID meetingId, UUID sessionId) {
		return """
				{
				  "event": "meeting.ended",
				  "meeting": {
				    "id": "%s",
				    "sessionId": "%s",
				    "title": "Q4 Planning Sync",
				    "status": "LIVE",
				    "createdAt": "2024-12-13T06:57:09.736Z",
				    "startedAt": "2024-12-13T06:57:09.736Z",
				    "endedAt": "2024-12-13T07:04:37.052Z",
				    "organizedBy": { "id": "%s", "name": "Alice Johnson" }
				  },
				  "reason": "HOST_ENDED_MEETING"
				}
				""".formatted(meetingId, sessionId, ORGANIZER_ID);
	}

	private String transcript(
			UUID meetingId,
			UUID sessionId,
			UUID transcriptId,
			int sequence,
			String speakerId,
			String speakerName,
			String content,
			String startOffset,
			String endOffset) {
		return """
				{
				  "event": "meeting.transcript",
				  "meeting": { "id": "%s", "sessionId": "%s" },
				  "data": {
				    "transcriptId": "%s",
				    "sequenceNumber": %d,
				    "speaker": { "id": "%s", "name": "%s" },
				    "content": "%s",
				    "startOffset": "%s",
				    "endOffset": "%s",
				    "language": "en"
				  }
				}
				""".formatted(meetingId, sessionId, transcriptId, sequence, speakerId, speakerName, content, startOffset, endOffset);
	}

	private String transcriptNumeric(UUID meetingId, UUID sessionId, UUID transcriptId, int sequence, String content) {
		return """
				{
				  "event": "meeting.transcript",
				  "meeting": { "id": "%s", "sessionId": "%s" },
				  "data": {
				    "transcriptId": "%s",
				    "sequenceNumber": %d,
				    "speaker": { "id": "%s", "name": "Soulside" },
				    "content": "%s",
				    "startOffset": 34,
				    "endOffset": 41,
				    "language": "en"
				  }
				}
				""".formatted(meetingId, sessionId, transcriptId, sequence, ORGANIZER_ID, content);
	}
}
