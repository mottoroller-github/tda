package de.tda.shared.exception;

import de.tda.repository.domain.exception.GitRepositoryNotFoundException;
import de.tda.repository.domain.exception.GitRepositoryRegistrationException;
import de.tda.repository.domain.exception.GitRepositoryRevisionNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GitRepositoryRegistrationException.class)
    public ProblemDetail handleGitRepositoryRegistrationException(
            GitRepositoryRegistrationException exception
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                exception.getMessage()
        );

        problemDetail.setTitle("Repository registration failed");
        problemDetail.setType(URI.create(
                "https://tda.local/problems/repository-registration"
        ));

        return problemDetail;
    }

    @ExceptionHandler(GitRepositoryNotFoundException.class)
    public ProblemDetail handleGitRepositoryNotFoundException(
            GitRepositoryNotFoundException exception
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problemDetail.setTitle("Repository not found");
        problemDetail.setType(URI.create(
                "https://tda.local/problems/repository-not-found"
        ));

        return problemDetail;
    }

    @ExceptionHandler(GitRepositoryRevisionNotFoundException.class)
    public ProblemDetail handleGitRepositoryRevisionNotFoundException(
            GitRepositoryRevisionNotFoundException exception
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );

        problemDetail.setTitle("Repository revision not found");
        problemDetail.setType(URI.create(
                "https://tda.local/problems/repository-revision-not-found"
        ));

        return problemDetail;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidationException(
            MethodArgumentNotValidException exception
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Request validation failed"
        );

        problemDetail.setTitle("Invalid request");

        String validationMessage = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Invalid request");

        problemDetail.setProperty("validationError", validationMessage);

        return problemDetail;
    }
}
