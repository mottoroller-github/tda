package de.tda.repository.api.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterGitRepositoryRequest(

        @NotBlank(message = "Clone URL must not be blank")
        String cloneUrl,

        @NotBlank(message = "Display name must not be blank")
        String displayName,

        @NotBlank(message = "Default branch must not be blank")
        String defaultBranch

) {
}
