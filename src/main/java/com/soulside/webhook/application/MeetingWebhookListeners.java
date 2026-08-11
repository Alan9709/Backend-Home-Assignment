package com.soulside.webhook.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.soulside.webhook.application.event.MeetingEndedEvent;
import com.soulside.webhook.application.event.MeetingStartedEvent;
import com.soulside.webhook.application.event.TranscriptReceivedEvent;

/**
 * Async consumers.
 */
@Component
public class MeetingWebhookListeners {

	private static final Logger log = LoggerFactory.getLogger(MeetingWebhookListeners.class);

	private final MeetingLifecycleService lifecycle;

	public MeetingWebhookListeners(MeetingLifecycleService lifecycle) {
		this.lifecycle = lifecycle;
	}

	@Async("webhookExecutor")
	@EventListener
	public void onStarted(MeetingStartedEvent event) {
		log.info("Processing meeting.started sessionId={}", event.sessionId());
		lifecycle.onStarted(event);
	}

	@Async("webhookExecutor")
	@EventListener
	public void onTranscript(TranscriptReceivedEvent event) {
		log.info("Processing meeting.transcript transcriptId={} sequence={}", event.transcriptId(),
				event.sequenceNumber());
		lifecycle.onTranscript(event);
	}

	@Async("webhookExecutor")
	@EventListener
	public void onEnded(MeetingEndedEvent event) {
		log.info("Processing meeting.ended sessionId={}", event.sessionId());
		lifecycle.onEnded(event);
	}
}
