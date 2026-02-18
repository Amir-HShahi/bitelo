package dev.burgerman.bitelo.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import dev.burgerman.bitelo.model.dto.ErrorResponse;
import dev.burgerman.bitelo.model.enums.DomainErrorType;
import dev.burgerman.bitelo.model.exception.*;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    /*
     * --------------------------------------------------------------------- *
     * VALIDATION ERRORS
     * ---------------------------------------------------------------------
     */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ErrorResponse handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest req) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        String traceId = getTraceId(req);
        log.warn("Validation failed (traceId={}): {} errors on {}",
                traceId, errors.size(), req.getRequestURI());

        ErrorResponse response = new ErrorResponse(
                DomainErrorType.VALIDATION_ERROR,
                "Validation failed",
                req.getRequestURI(),
                traceId);
        response.setFieldErrors(errors);
        return response;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ErrorResponse handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest req) {

        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> {
                            String path = violation.getPropertyPath().toString();
                            return path.contains(".")
                                    ? path.substring(path.lastIndexOf('.') + 1)
                                    : path;
                        },
                        ConstraintViolation::getMessage,
                        (existing, replacement) -> existing));

        String traceId = getTraceId(req);
        log.warn("Constraint violation (traceId={}): {} on {}",
                traceId, ex.getMessage(), req.getRequestURI());

        ErrorResponse response = new ErrorResponse(
                DomainErrorType.VALIDATION_ERROR,
                "Invalid parameter",
                req.getRequestURI(),
                traceId);
        response.setFieldErrors(errors);
        return response;
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ErrorResponse handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest req) {

        Class<?> requiredType = ex.getRequiredType();
        String typeName = requiredType != null ? requiredType.getSimpleName() : "unknown";
        String error = String.format("Parameter '%s' should be of type %s",
                ex.getName(),
                typeName);

        String traceId = getTraceId(req);
        log.warn("Type mismatch (traceId={}): {} on {}",
                traceId, error, req.getRequestURI());

        ErrorResponse response = new ErrorResponse(
                DomainErrorType.VALIDATION_ERROR,
                "Type mismatch",
                req.getRequestURI(),
                traceId);
        response.setFieldErrors(Map.of(ex.getName(), error));
        return response;
    }

    /*
     * --------------------------------------------------------------------- *
     * 4xx CLIENT ERRORS
     * ---------------------------------------------------------------------
     */
    @ExceptionHandler(BadRequestException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public ErrorResponse handleBadRequest(BadRequestException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    @ResponseBody
    public ErrorResponse handleUserAlreadyExists(UserAlreadyExistsException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ResponseBody
    public ErrorResponse handleInvalidCredentials(InvalidCredentialsException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UnverifiedUserException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ResponseBody
    public ErrorResponse handleUnverifiedUser(UnverifiedUserException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(InvalidTokenException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ResponseBody
    public ErrorResponse handleInvalidToken(InvalidTokenException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public ErrorResponse handleUserNotFound(UserNotFoundException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(RateLimitExceededException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    @ResponseBody
    public ErrorResponse handleRateLimit(RateLimitExceededException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public ErrorResponse handleNotFound(NotFoundException ex, HttpServletRequest req) {
        return buildErrorResponse(ex, req, HttpStatus.NOT_FOUND);
    }

    /*
     * --------------------------------------------------------------------- *
     * 5xx SERVER ERRORS (fallback)
     * ---------------------------------------------------------------------
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ResponseBody
    public ErrorResponse handleGenericException(Exception ex, HttpServletRequest req) {
        log.error("Unexpected exception (traceId={})", getTraceId(req), ex);
        DomainException domainException = new DomainException(
                "An internal error occurred. Please try again later.",
                DomainErrorType.INTERNAL_SERVER_ERROR);

        return buildErrorResponse(domainException, req, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    private ErrorResponse buildErrorResponse(
            DomainException ex,
            HttpServletRequest req,
            HttpStatus status) {
        return buildErrorResponse(ex, req, status, ex.getMessage(), ex.getErrorType());
    }

    private ErrorResponse buildErrorResponse(
            DomainException ex,
            HttpServletRequest req,
            HttpStatus status,
            String message,
            DomainErrorType errorType) {
        String traceId = getTraceId(req);
        logClientError(status, ex, traceId);
        return new ErrorResponse(
                errorType,
                message,
                req.getRequestURI(),
                traceId);
    }

    private String getTraceId(HttpServletRequest req) {
        String header = req.getHeader("X-Trace-Id");
        if (header != null && !header.isBlank()) {
            return header;
        }
        return UUID.randomUUID().toString();
    }

    private void logClientError(HttpStatus status, DomainException ex, String traceId) {
        if (status.is5xxServerError()) {
            log.error("Server error (traceId={}): {}", traceId, ex.toString(), ex);
        } else {
            log.warn("{} (traceId={}): {}", status.value(), traceId, ex.getMessage());
        }
    }
}