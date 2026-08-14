# edge_cases.ps1 — Named edge cases from the assignment
# Usage: .\scripts\edge_cases.ps1 [BASE_URL]
# Uses IDs distinct from simulate_meeting.ps1.

param(
    [string]$BaseUrl = "http://localhost:8080"
)

$WebhookUrl = "$BaseUrl/api/webhooks"
$MeetingId = "11111111-1111-1111-1111-111111111111"
$SessionId = "22222222-2222-2222-2222-222222222222"
$SessionB = "33333333-3333-3333-3333-333333333333"
$OrganizerId = "70c5d391-5bca-4cf3-9907-bec205798adb"

function Post-Json([string]$Label, [string]$Body) {
    Write-Host "=== $Label ==="
    curl.exe -s -D - -o - -X POST $WebhookUrl -H "Content-Type: application/json" -d $Body
    Write-Host ""
    Start-Sleep -Seconds 1
}

Post-Json "started" @"
{"event":"meeting.started","meeting":{"id":"$MeetingId","sessionId":"$SessionId","title":"Edge-case lab","roomName":"lab","status":"LIVE","createdAt":"2024-12-13T06:57:09.736Z","startedAt":"2024-12-13T06:57:09.736Z","organizedBy":{"id":"$OrganizerId","name":"Alice Johnson"}}}
"@

Post-Json "duplicate started" @"
{"event":"meeting.started","meeting":{"id":"$MeetingId","sessionId":"$SessionId","title":"Edge-case lab","roomName":"lab","status":"LIVE","createdAt":"2024-12-13T06:57:09.736Z","startedAt":"2024-12-13T06:57:09.736Z","organizedBy":{"id":"$OrganizerId","name":"Alice Johnson"}}}
"@

Post-Json "transcript seq 2 (numeric offsets)" @"
{"event":"meeting.transcript","meeting":{"id":"$MeetingId","sessionId":"$SessionId"},"data":{"transcriptId":"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1","sequenceNumber":2,"speaker":{"id":"$OrganizerId","name":"Alice Johnson"},"content":"Numeric offset chunk.","startOffset":34,"endOffset":41,"language":"en"}}
"@

Post-Json "transcript seq 1 (out of order, clock offsets)" @"
{"event":"meeting.transcript","meeting":{"id":"$MeetingId","sessionId":"$SessionId"},"data":{"transcriptId":"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2","sequenceNumber":1,"speaker":{"id":"$OrganizerId","name":"Alice Johnson"},"content":"Clock offset chunk.","startOffset":"00:00:02.100","endOffset":"00:00:05.200","language":"en"}}
"@

Post-Json "duplicate transcriptId" @"
{"event":"meeting.transcript","meeting":{"id":"$MeetingId","sessionId":"$SessionId"},"data":{"transcriptId":"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1","sequenceNumber":2,"speaker":{"id":"$OrganizerId","name":"Alice Johnson"},"content":"Should be ignored.","startOffset":34,"endOffset":41,"language":"en"}}
"@

Post-Json "second LIVE session same meeting" @"
{"event":"meeting.started","meeting":{"id":"$MeetingId","sessionId":"$SessionB","title":"Edge-case lab","roomName":"lab","createdAt":"2024-12-13T07:00:00.000Z","startedAt":"2024-12-13T07:00:00.000Z","organizedBy":{"id":"$OrganizerId","name":"Alice Johnson"}}}
"@

Post-Json "ended (status LIVE in payload is ignored)" @"
{"event":"meeting.ended","meeting":{"id":"$MeetingId","sessionId":"$SessionId","title":"Edge-case lab","status":"LIVE","createdAt":"2024-12-13T06:57:09.736Z","startedAt":"2024-12-13T06:57:09.736Z","endedAt":"2024-12-13T07:04:37.052Z","organizedBy":{"id":"$OrganizerId","name":"Alice Johnson"}},"reason":"HOST_ENDED_MEETING"}
"@

Post-Json "late transcript after ended" @"
{"event":"meeting.transcript","meeting":{"id":"$MeetingId","sessionId":"$SessionId"},"data":{"transcriptId":"aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3","sequenceNumber":3,"speaker":{"id":"$OrganizerId","name":"Alice Johnson"},"content":"Said after hang-up.","startOffset":"00:00:12.000","endOffset":"00:00:13.000","language":"en"}}
"@

Post-Json "started after ended (must stay ENDED)" @"
{"event":"meeting.started","meeting":{"id":"$MeetingId","sessionId":"$SessionId","title":"Edge-case lab","roomName":"lab","createdAt":"2024-12-13T06:57:09.736Z","startedAt":"2024-12-13T06:57:09.736Z","organizedBy":{"id":"$OrganizerId","name":"Alice Johnson"}}}
"@

Post-Json "unknown event (expect 400)" @"
{"event":"meeting.paused","meeting":{"id":"$MeetingId","sessionId":"$SessionId"}}
"@

Write-Host "=== Verify ==="
Write-Host "GET $BaseUrl/api/meetings/$MeetingId"
Write-Host "GET $BaseUrl/api/meetings/$MeetingId/sessions/$SessionId/transcript"
Write-Host "Expect: one ENDED session with segments 1,2,3; second session $SessionB still LIVE."
curl.exe -s "$BaseUrl/api/meetings/$MeetingId"
Write-Host ""
curl.exe -s "$BaseUrl/api/meetings/$MeetingId/sessions/$SessionId/transcript"
Write-Host ""
