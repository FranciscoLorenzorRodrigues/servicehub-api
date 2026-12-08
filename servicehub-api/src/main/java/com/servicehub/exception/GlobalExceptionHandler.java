
package com.servicehub.exception;

import org.springframework.http.ResponseEntity;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ProblemDetail problem(
            HttpStatus status,
            String title,
            String detail,
            HttpServletRequest req,
            String type
    ) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, detail);
        p.setTitle(title);
        p.setType(URI.create("urn:servicehub:problem:" + type));
        p.setInstance(URI.create(req.getRequestURI()));
        p.setProperty("timestamp", OffsetDateTime.now());
        return p;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> validation(
            MethodArgumentNotValidException e,
            HttpServletRequest r
    ) {
        ProblemDetail p = problem(
            HttpStatus.BAD_REQUEST,
            "Dados inválidos",
            "Um ou mais campos são inválidos.",
            r,
            "validation"
        );

        p.setProperty(
            "errors",
            e.getBindingResult().getFieldErrors().stream()
                .map(x -> Map.of(
                    "field", x.getField(),
                    "message", Objects.toString(
                        x.getDefaultMessage(),
                        "Inválido"
                    )
                ))
                .toList()
        );

        return ResponseEntity.badRequest()
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(p);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    ResponseEntity<ProblemDetail> notFound(
            ResourceNotFoundException e,
            HttpServletRequest r
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem(
                HttpStatus.NOT_FOUND,
                "Recurso não encontrado",
                e.getMessage(),
                r,
                "not-found"
            ));
    }

    @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
    ResponseEntity<ProblemDetail> forbidden(
            org.springframework.security.access.AccessDeniedException e,
            HttpServletRequest r
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem(
                HttpStatus.FORBIDDEN,
                "Acesso negado",
                e.getMessage(),
                r,
                "forbidden"
            ));
    }

    @ExceptionHandler(IllegalStateException.class)
    ResponseEntity<ProblemDetail> conflict(
            IllegalStateException e,
            HttpServletRequest r
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem(
                HttpStatus.CONFLICT,
                "Conflito",
                e.getMessage(),
                r,
                "conflict"
            ));
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    ResponseEntity<ProblemDetail> invalidCredentials(
            InvalidCredentialsException e,
            HttpServletRequest r
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem(
                HttpStatus.UNAUTHORIZED,
                "Não autorizado",
                e.getMessage(),
                r,
                "unauthorized"
            ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ProblemDetail> badRequest(
            IllegalArgumentException e,
            HttpServletRequest r
    ) {
        return ResponseEntity.badRequest()
            .contentType(MediaType.APPLICATION_PROBLEM_JSON)
            .body(problem(
                HttpStatus.BAD_REQUEST,
                "Requisição inválida",
                e.getMessage(),
                r,
                "bad-request"
            ));
    }
}
