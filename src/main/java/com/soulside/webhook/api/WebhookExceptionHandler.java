package com.soulside.webhook.api;

import java.net.URI;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.soulside.webhook.domain.OffsetParseException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class WebhookExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	ProblemDetail handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
		problem.setTitle("Resource not found");
		problem.setInstance(URI.create(request.getRequestURI()));
		return problem;
	}

	@ExceptionHandler(WebhookValidationException.class)
	ProblemDetail handleValidation(WebhookValidationException ex, HttpServletRequest request) {
		ProblemDetail problem = base(ex.getMessage(), request);
		problem.setProperty("event", ex.getEvent());
		problem.setProperty("field", ex.getField());
		return problem;
	}

	@ExceptionHandler(OffsetParseException.class)
	ProblemDetail handleOffset(OffsetParseException ex, HttpServletRequest request) {
		ProblemDetail problem = base(ex.getMessage(), request);
		problem.setProperty("field", "data.startOffset");
		return problem;
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	ProblemDetail handleBeanValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
		String detail = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + " " + error.getDefaultMessage())
				.collect(Collectors.joining("; "));
		if (detail.isBlank()) {
			detail = "Request body is invalid";
		}
		String field = ex.getBindingResult().getFieldErrors().isEmpty()
				? null
				: ex.getBindingResult().getFieldErrors().getFirst().getField();
		ProblemDetail problem = base(detail, request);
		if (field != null) {
			problem.setProperty("field", field);
		}
		return problem;
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	ProblemDetail handleUnreadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
		return base("Malformed JSON payload", request);
	}

	private ProblemDetail base(String detail, HttpServletRequest request) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
		problem.setTitle("Invalid webhook payload");
		problem.setInstance(URI.create(request.getRequestURI()));
		return problem;
	}
}
