package de.tda.review.domain.exception;

import java.util.UUID;

public class ReviewSessionNotFoundException extends RuntimeException {

    public ReviewSessionNotFoundException(UUID reviewSessionId) {
        super("Review session not found: " + reviewSessionId);
    }
}
