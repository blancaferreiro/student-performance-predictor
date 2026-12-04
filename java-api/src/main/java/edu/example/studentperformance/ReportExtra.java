package edu.example.studentperformance;

import java.util.EnumSet;
import java.util.Set;

public enum ReportExtra {
    STATISTICS("statistics"),
    PREDICTIONS("predictions"),
    SUMMARY("summary");

    private final String value;

    ReportExtra(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Set<ReportExtra> parse(String raw) {
        Set<ReportExtra> extras = EnumSet.noneOf(ReportExtra.class);

        if (raw == null || raw.isBlank()) {
            return extras;
        }

        for (String token : raw.split(",")) {
            String cleaned = token.trim();

            if (cleaned.isEmpty()) {
                continue;
            }

            extras.add(from(cleaned));
        }

        return extras;
    }

    public static ReportExtra from(String value) {
        for (ReportExtra extra : values()) {
            if (extra.value.equalsIgnoreCase(value)) {
                return extra;
            }
        }

        throw new IllegalArgumentException(
                "Unknown report decorator: " + value);
    }
}
