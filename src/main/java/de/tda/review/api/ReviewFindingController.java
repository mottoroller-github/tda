package de.tda.review.api;

import de.tda.review.api.dto.ReviewFindingResponse;
import de.tda.review.application.GetReviewFindingsUseCase;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class ReviewFindingController {

    private final GetReviewFindingsUseCase getReviewFindingsUseCase;

    public ReviewFindingController(
            GetReviewFindingsUseCase getReviewFindingsUseCase
    ) {
        this.getReviewFindingsUseCase = getReviewFindingsUseCase;
    }

    @GetMapping("/review-sessions/{reviewSessionId}/findings")
    public List<ReviewFindingResponse> getByReviewSession(
            @PathVariable UUID reviewSessionId
    ) {
        return getReviewFindingsUseCase
                .findByReviewSessionId(reviewSessionId)
                .stream()
                .map(ReviewFindingResponse::from)
                .toList();
    }

    @GetMapping("/revisions/{revisionId}/findings")
    public List<ReviewFindingResponse> getByRevision(
            @PathVariable UUID revisionId
    ) {
        return getReviewFindingsUseCase
                .findByRevisionId(revisionId)
                .stream()
                .map(ReviewFindingResponse::from)
                .toList();
    }
}
