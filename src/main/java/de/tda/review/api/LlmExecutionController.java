package de.tda.review.api;

import de.tda.review.api.dto.LlmExecutionResponse;
import de.tda.review.application.GetLlmExecutionsUseCase;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/review-sessions")
public class LlmExecutionController {

    private final GetLlmExecutionsUseCase getLlmExecutionsUseCase;

    public LlmExecutionController(
            GetLlmExecutionsUseCase getLlmExecutionsUseCase
    ) {
        this.getLlmExecutionsUseCase = getLlmExecutionsUseCase;
    }

    @GetMapping("/{reviewSessionId}/llm-executions")
    public List<LlmExecutionResponse> getLlmExecutions(
            @PathVariable UUID reviewSessionId
    ) {
        return getLlmExecutionsUseCase.execute(reviewSessionId)
                .stream()
                .map(LlmExecutionResponse::from)
                .toList();
    }
}
