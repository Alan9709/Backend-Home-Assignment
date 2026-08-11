package com.soulside.webhook.api;

public class WebhookValidationException extends RuntimeException {

	private final String event;
	private final String field;

	public WebhookValidationException(String event, String field, String message) {
		super(message);
		this.event = event;
		this.field = field;
	}

	public String getEvent() {
		return event;
	}

	public String getField() {
		return field;
	}
}
