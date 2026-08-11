package com.soulside.webhook.api.dto;

import java.util.UUID;

public record WebhookAcceptedResponse(String status, String event, UUID sessionId) {
}
