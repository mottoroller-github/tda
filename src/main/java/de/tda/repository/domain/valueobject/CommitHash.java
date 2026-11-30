package de.tda.repository.domain.valueobject;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public record CommitHash(String value) {

    private static final Pattern HASH_PATTERN =
            Pattern.compile("^(?:[0-9a-f]{40}|[0-9a-f]{64})$");

    public CommitHash {
        Objects.requireNonNull(value, "Commit hash must not be null");

        value = value.toLowerCase(Locale.ROOT);

        if (!HASH_PATTERN.matcher(value).matches()) {
            throw new IllegalArgumentException(
                    "Commit hash must be a valid SHA-1 or SHA-256 hash"
            );
        }
    }
}
