package com.soulside.webhook.domain;

public final class OffsetFormatter {

	private OffsetFormatter() {
	}

	public static String toClock(long offsetMs) {
		long millis = Math.max(0L, offsetMs);
		long hours = millis / 3_600_000L;
		long minutes = (millis % 3_600_000L) / 60_000L;
		long seconds = (millis % 60_000L) / 1_000L;
		long remainder = millis % 1_000L;
		return "%02d:%02d:%02d.%03d".formatted(hours, minutes, seconds, remainder);
	}
}
