package com.soulside.webhook.infrastructure;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import com.soulside.webhook.application.WebhookEventPublisher;
import com.soulside.webhook.application.event.MeetingEndedEvent;
import com.soulside.webhook.application.event.MeetingStartedEvent;
import com.soulside.webhook.application.event.TranscriptReceivedEvent;

@Component
public class SpringWebhookEventPublisher implements WebhookEventPublisher {

	private final ApplicationEventPublisher publisher;

	public SpringWebhookEventPublisher(ApplicationEventPublisher publisher) {
		this.publisher = publisher;
	}

	@Override
	public void publish(MeetingStartedEvent event) {
		publisher.publishEvent(event);
	}

	@Override
	public void publish(TranscriptReceivedEvent event) {
		publisher.publishEvent(event);
	}

	@Override
	public void publish(MeetingEndedEvent event) {
		publisher.publishEvent(event);
	}
}
