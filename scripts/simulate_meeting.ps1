# simulate_meeting.ps1 — Happy-path simulation script
# Usage: .\scripts\simulate_meeting.ps1 [BASE_URL]

param(
    [string]$BaseUrl = "http://localhost:8080"
)

$WebhookUrl = "$BaseUrl/api/webhooks"
$MeetingId = "50c8940e-1b97-402a-97d6-2708b7feca41"
$SessionId = "05e57591-d89e-45c9-ae44-08dc1eaad0e0"
$OrganizerId = "70c5d391-5bca-4cf3-9907-bec205798adb"

function Post-Json([string]$Label, [string]$Body) {
    Write-Host "=== $Label ==="
    curl.exe -s -X POST $WebhookUrl -H "Content-Type: application/json" -d $Body
    Write-Host ""
    Start-Sleep -Seconds 1
}

Post-Json "Sending meeting.started" @"
{
  "event": "meeting.started",
  "meeting": {
    "id": "$MeetingId",
    "sessionId": "$SessionId",
    "title": "Q4 Planning Sync",
    "roomName": "lcfvaa-absxch",
    "status": "LIVE",
    "createdAt": "2024-12-13T06:57:09.736Z",
    "startedAt": "2024-12-13T06:57:09.736Z",
    "organizedBy": { "id": "$OrganizerId", "name": "Alice Johnson" }
  }
}
"@

$speakers = @("Alice Johnson", "Bob Smith", "Alice Johnson")
$speakerIds = @(
    "70c5d391-5bca-4cf3-9907-bec205798adb",
    "82d6e402-6cdb-5df4-a018-19ed2fbce1bc",
    "70c5d391-5bca-4cf3-9907-bec205798adb"
)
$contents = @(
    "Alright, let us get started with the Q4 planning.",
    "Sure. I have the revenue projections ready to share.",
    "Great, go ahead and walk us through the numbers."
)
$startOffsets = @("00:00:02.100", "00:00:05.800", "00:00:09.400")
$endOffsets = @("00:00:05.200", "00:00:08.900", "00:00:12.600")

for ($i = 0; $i -lt 3; $i++) {
    $seq = $i + 1
    $transcriptId = [guid]::NewGuid().ToString()
    Post-Json "Sending transcript chunk #$seq" @"
{
  "event": "meeting.transcript",
  "meeting": { "id": "$MeetingId", "sessionId": "$SessionId" },
  "data": {
    "transcriptId": "$transcriptId",
    "sequenceNumber": $seq,
    "speaker": { "id": "$($speakerIds[$i])", "name": "$($speakers[$i])" },
    "content": "$($contents[$i])",
    "startOffset": "$($startOffsets[$i])",
    "endOffset": "$($endOffsets[$i])",
    "language": "en"
  }
}
"@
}

Post-Json "Sending meeting.ended" @"
{
  "event": "meeting.ended",
  "meeting": {
    "id": "$MeetingId",
    "sessionId": "$SessionId",
    "title": "Q4 Planning Sync",
    "status": "LIVE",
    "createdAt": "2024-12-13T06:57:09.736Z",
    "startedAt": "2024-12-13T06:57:09.736Z",
    "endedAt": "2024-12-13T07:04:37.052Z",
    "organizedBy": { "id": "$OrganizerId", "name": "Alice Johnson" }
  },
  "reason": "HOST_ENDED_MEETING"
}
"@

Write-Host "=== Simulation complete ==="
Write-Host "Verify: GET $BaseUrl/api/meetings/$MeetingId"
Write-Host "Transcript: GET $BaseUrl/api/meetings/$MeetingId/sessions/$SessionId/transcript"
