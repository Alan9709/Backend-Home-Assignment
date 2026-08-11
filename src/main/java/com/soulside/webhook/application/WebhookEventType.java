package com.soulside.webhook.application;

import java.util.Arrays;
import java.util.Optional;

public enum WebhookEventType {

	MEETING_STARTED("meeting.started"),
	MEETING_TRANSCRIPT("meeting.transcript"),
	MEETING_ENDED("meeting.ended");

	private final String wireValue;

	WebhookEventType(String wireValue) {
		this.wireValue = wireValue;
	}

	public String wireValue() {
		return wireValue;
	}

	public static Optional<WebhookEventType> fromWireValue(String event) {
		if (event == null) {
			return Optional.empty();
		}
		return Arrays.stream(values())
				.filter(type -> type.wireValue.equals(event))
				.findFirst();
	}
}
