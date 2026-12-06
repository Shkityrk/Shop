package com.shop.common.error;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Единый обработчик ошибок всех сервисов.
 *
 * Тело ответа — RFC 7807 ProblemDetail: фронтенд читает поле {@code detail},
 * в которое кладётся то же сообщение, что отдавал FastAPI-сервис.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail notFound(NotFoundException ex) {
        return problemOf(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail forbidden(ForbiddenException ex) {
        return problemOf(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getDefaultMessage() == null ? "Ошибка валидации" : error.getDefaultMessage())
                .orElse("Ошибка валидации");
        return problemOf(HttpStatus.BAD_REQUEST, message);
    }

    /**
     * Битый JSON в теле запроса (Python отдавал 422, по решению проекта — 400).
     * Текст сообщения новый (в Python-сервисах аналога нет).
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail unreadable(HttpMessageNotReadableException ex) {
        return problemOf(HttpStatus.BAD_REQUEST, "Malformed request body");
    }

    /**
     * Нечисловое значение query/path-параметра (например ?skip=abc).
     * Текст сообщения новый (в Python-сервисах аналога нет).
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail typeMismatch(MethodArgumentTypeMismatchException ex) {
        return problemOf(HttpStatus.BAD_REQUEST, "Invalid parameter value");
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail unexpected(Exception ex) {
        log.error("Unhandled exception", ex);
        return problemOf(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");
    }

    private ProblemDetail problemOf(HttpStatus status, String message) {
        return ProblemDetail.forStatusAndDetail(status, message);
    }
}
