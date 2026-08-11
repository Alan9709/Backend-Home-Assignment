package com.soulside.webhook.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class WebhookControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void validStartedReturnsAccepted() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.started",
								  "meeting": {
								    "id": "50c8940e-1b97-402a-97d6-2708b7feca41",
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0",
								    "title": "Q4 Planning Sync",
								    "roomName": "lcfvaa-absxch",
								    "status": "LIVE",
								    "createdAt": "2024-12-13T06:57:09.736Z",
								    "startedAt": "2024-12-13T06:57:09.736Z",
								    "organizedBy": {
								      "id": "70c5d391-5bca-4cf3-9907-bec205798adb",
								      "name": "Alice Johnson"
								    }
								  }
								}
								"""))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.status").value("ACCEPTED"))
				.andExpect(jsonPath("$.event").value("meeting.started"))
				.andExpect(jsonPath("$.sessionId").value("05e57591-d89e-45c9-ae44-08dc1eaad0e0"));
	}

	@Test
	void validTranscriptWithClockOffsetReturnsAccepted() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.transcript",
								  "meeting": {
								    "id": "50c8940e-1b97-402a-97d6-2708b7feca41",
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0"
								  },
								  "data": {
								    "transcriptId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
								    "sequenceNumber": 1,
								    "speaker": {
								      "id": "70c5d391-5bca-4cf3-9907-bec205798adb",
								      "name": "Alice Johnson"
								    },
								    "content": "Alright, let us get started.",
								    "startOffset": "00:00:02.100",
								    "endOffset": "00:00:05.200",
								    "language": "en"
								  }
								}
								"""))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.status").value("ACCEPTED"));
	}

	@Test
	void malformedJsonReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.title").value("Invalid webhook payload"))
				.andExpect(jsonPath("$.detail").value("Malformed JSON payload"));
	}

	@Test
	void unknownEventReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.paused",
								  "meeting": {
								    "id": "50c8940e-1b97-402a-97d6-2708b7feca41",
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0"
								  }
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("event"))
				.andExpect(jsonPath("$.detail").value("Unknown event type"));
	}

	@Test
	void transcriptWithoutDataReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.transcript",
								  "meeting": {
								    "id": "50c8940e-1b97-402a-97d6-2708b7feca41",
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0"
								  }
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("data"));
	}

	@Test
	void missingMeetingIdReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.started",
								  "meeting": {
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0",
								    "title": "Q4 Planning Sync",
								    "startedAt": "2024-12-13T06:57:09.736Z",
								    "organizedBy": {
								      "id": "70c5d391-5bca-4cf3-9907-bec205798adb",
								      "name": "Alice Johnson"
								    }
								  }
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("meeting.id"));
	}

	@Test
	void sequenceNumberZeroReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.transcript",
								  "meeting": {
								    "id": "50c8940e-1b97-402a-97d6-2708b7feca41",
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0"
								  },
								  "data": {
								    "transcriptId": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
								    "sequenceNumber": 0,
								    "speaker": {
								      "id": "70c5d391-5bca-4cf3-9907-bec205798adb",
								      "name": "Alice Johnson"
								    },
								    "content": "nope",
								    "startOffset": "00:00:01.000",
								    "endOffset": "00:00:02.000"
								  }
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("data.sequenceNumber"));
	}

	@Test
	void endedWithoutEndedAtReturnsBadRequest() throws Exception {
		mockMvc.perform(post("/api/webhooks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "event": "meeting.ended",
								  "meeting": {
								    "id": "50c8940e-1b97-402a-97d6-2708b7feca41",
								    "sessionId": "05e57591-d89e-45c9-ae44-08dc1eaad0e0"
								  }
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.field").value("meeting.endedAt"));
	}
}
