package com.soulside.webhook.api;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soulside.webhook.api.dto.WebhookAcceptedResponse;
import com.soulside.webhook.api.dto.WebhookRequest;
import com.soulside.webhook.application.WebhookIngressService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {

	private final WebhookIngressService ingress;

	public WebhookController(WebhookIngressService ingress) {
		this.ingress = ingress;
	}

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<WebhookAcceptedResponse> accept(@Valid @RequestBody WebhookRequest request) {
		return ResponseEntity.accepted().body(ingress.accept(request));
	}
}
