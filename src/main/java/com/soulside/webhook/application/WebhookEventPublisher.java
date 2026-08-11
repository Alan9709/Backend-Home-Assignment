package com.soulside.webhook.application;

import com.soulside.webhook.application.event.MeetingEndedEvent;
import com.soulside.webhook.application.event.MeetingStartedEvent;
import com.soulside.webhook.application.event.TranscriptReceivedEvent;

public interface WebhookEventPublisher {

	void publish(MeetingStartedEvent event);

	void publish(TranscriptReceivedEvent event);

	void publish(MeetingEndedEvent event);
}
