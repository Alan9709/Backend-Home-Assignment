package com.soulside.webhook.domain;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Converts webhook offsets to milliseconds from session start.
 * Accepts a JSON number of seconds ({@code 34}), a numeric string ({@code "34"}),
 * or a clock string ({@code 00:00:02.100}).
 */
public final class OffsetParser {

	private static final Pattern CLOCK = Pattern.compile("^(\\d+):(\\d{2}):(\\d{2})(?:\\.(\\d{1,3}))?$");
	private static final Pattern SECONDS = Pattern.compile("^(\\d+)(?:\\.(\\d+))?$");

	private OffsetParser() {
	}

	public static long toMillis(Number seconds) {
		if (seconds == null) {
			throw new OffsetParseException("offset is required");
		}
		return Math.round(seconds.doubleValue() * 1_000.0d);
	}

	public static long toMillis(Object raw) {
		if (raw == null) {
			throw new OffsetParseException("offset is required");
		}
		if (raw instanceof Number number) {
			return toMillis(number);
		}
		if (raw instanceof String string) {
			return toMillis(string);
		}
		throw new OffsetParseException("unrecognized offset: " + raw);
	}

	public static long toMillis(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new OffsetParseException("offset is required");
		}
		String value = raw.trim();

		Matcher clock = CLOCK.matcher(value);
		if (clock.matches()) {
			long hours = Long.parseLong(clock.group(1));
			long minutes = Long.parseLong(clock.group(2));
			long seconds = Long.parseLong(clock.group(3));
			if (minutes > 59 || seconds > 59) {
				throw new OffsetParseException("invalid clock offset: " + raw);
			}
			return hours * 3_600_000L + minutes * 60_000L + seconds * 1_000L + fractionToMillis(clock.group(4));
		}

		Matcher numeric = SECONDS.matcher(value);
		if (numeric.matches()) {
			long wholeSeconds = Long.parseLong(numeric.group(1));
			return wholeSeconds * 1_000L + fractionToMillis(numeric.group(2));
		}

		throw new OffsetParseException("unrecognized offset: " + raw);
	}

	private static long fractionToMillis(String fraction) {
		if (fraction == null || fraction.isEmpty()) {
			return 0L;
		}
		String millis = (fraction + "000").substring(0, 3);
		return Long.parseLong(millis);
	}
}
