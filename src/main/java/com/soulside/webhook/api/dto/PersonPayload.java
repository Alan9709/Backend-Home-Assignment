package com.soulside.webhook.api.dto;

import java.util.UUID;

public record PersonPayload(UUID id, String name) {
}
