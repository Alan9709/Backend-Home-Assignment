#!/bin/bash
# edge_cases.sh — Named edge cases from the assignment
# Usage: ./scripts/edge_cases.sh [BASE_URL]
# Uses IDs distinct from simulate_meeting.sh.

BASE_URL="${1:-http://localhost:8080}"
WEBHOOK_URL="$BASE_URL/api/webhooks"
MEETING_ID="11111111-1111-1111-1111-111111111111"
SESSION_ID="22222222-2222-2222-2222-222222222222"
SESSION_B="33333333-3333-3333-3333-333333333333"
ORGANIZER_ID="70c5d391-5bca-4cf3-9907-bec205798adb"

post() {
  echo "=== $1 ==="
  shift
  curl -s -D - -X POST "$WEBHOOK_URL" -H "Content-Type: application/json" -d "$1"
  echo ""
  sleep 1
}

post "started" "{\"event\":\"meeting.started\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\",\"title\":\"Edge-case lab\",\"roomName\":\"lab\",\"status\":\"LIVE\",\"createdAt\":\"2024-12-13T06:57:09.736Z\",\"startedAt\":\"2024-12-13T06:57:09.736Z\",\"organizedBy\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"}}}"

post "duplicate started" "{\"event\":\"meeting.started\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\",\"title\":\"Edge-case lab\",\"roomName\":\"lab\",\"status\":\"LIVE\",\"createdAt\":\"2024-12-13T06:57:09.736Z\",\"startedAt\":\"2024-12-13T06:57:09.736Z\",\"organizedBy\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"}}}"

post "transcript seq 2 (numeric offsets)" "{\"event\":\"meeting.transcript\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\"},\"data\":{\"transcriptId\":\"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1\",\"sequenceNumber\":2,\"speaker\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"},\"content\":\"Numeric offset chunk.\",\"startOffset\":34,\"endOffset\":41,\"language\":\"en\"}}"

post "transcript seq 1 (out of order, clock offsets)" "{\"event\":\"meeting.transcript\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\"},\"data\":{\"transcriptId\":\"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2\",\"sequenceNumber\":1,\"speaker\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"},\"content\":\"Clock offset chunk.\",\"startOffset\":\"00:00:02.100\",\"endOffset\":\"00:00:05.200\",\"language\":\"en\"}}"

post "duplicate transcriptId" "{\"event\":\"meeting.transcript\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\"},\"data\":{\"transcriptId\":\"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1\",\"sequenceNumber\":2,\"speaker\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"},\"content\":\"Should be ignored.\",\"startOffset\":34,\"endOffset\":41,\"language\":\"en\"}}"

post "second LIVE session same meeting" "{\"event\":\"meeting.started\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_B\",\"title\":\"Edge-case lab\",\"roomName\":\"lab\",\"createdAt\":\"2024-12-13T07:00:00.000Z\",\"startedAt\":\"2024-12-13T07:00:00.000Z\",\"organizedBy\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"}}}"

post "ended (status LIVE in payload is ignored)" "{\"event\":\"meeting.ended\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\",\"title\":\"Edge-case lab\",\"status\":\"LIVE\",\"createdAt\":\"2024-12-13T06:57:09.736Z\",\"startedAt\":\"2024-12-13T06:57:09.736Z\",\"endedAt\":\"2024-12-13T07:04:37.052Z\",\"organizedBy\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"}},\"reason\":\"HOST_ENDED_MEETING\"}"

post "late transcript after ended" "{\"event\":\"meeting.transcript\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\"},\"data\":{\"transcriptId\":\"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3\",\"sequenceNumber\":3,\"speaker\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"},\"content\":\"Said after hang-up.\",\"startOffset\":\"00:00:12.000\",\"endOffset\":\"00:00:13.000\",\"language\":\"en\"}}"

post "started after ended (must stay ENDED)" "{\"event\":\"meeting.started\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\",\"title\":\"Edge-case lab\",\"roomName\":\"lab\",\"createdAt\":\"2024-12-13T06:57:09.736Z\",\"startedAt\":\"2024-12-13T06:57:09.736Z\",\"organizedBy\":{\"id\":\"$ORGANIZER_ID\",\"name\":\"Alice Johnson\"}}}"

post "unknown event (expect 400)" "{\"event\":\"meeting.paused\",\"meeting\":{\"id\":\"$MEETING_ID\",\"sessionId\":\"$SESSION_ID\"}}"

echo "=== Verify ==="
echo "GET $BASE_URL/api/meetings/$MEETING_ID"
echo "GET $BASE_URL/api/meetings/$MEETING_ID/sessions/$SESSION_ID/transcript"
echo "Expect: one ENDED session with segments 1,2,3; second session $SESSION_B still LIVE."
curl -s "$BASE_URL/api/meetings/$MEETING_ID"
echo ""
curl -s "$BASE_URL/api/meetings/$MEETING_ID/sessions/$SESSION_ID/transcript"
echo ""
