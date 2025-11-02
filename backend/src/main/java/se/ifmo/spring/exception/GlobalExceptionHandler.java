package se.ifmo.spring.exception;

import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import se.ifmo.spring.dto.ErrorResponse;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, ValidationException.class, IllegalArgumentException.class})
    public ResponseEntity<ErrorResponse> handleValidationException(
            Exception ex,
            WebRequest request) {

        String message;
        if (ex instanceof MethodArgumentNotValidException manv) {
            message = manv.getBindingResult()
                    .getFieldErrors()
                    .stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .distinct()
                    .collect(Collectors.joining("; "));
        } else {
            message = ex.getMessage();
        }

        ErrorResponse body = new ErrorResponse(
                message
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(body);
    }

    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDataAccess(
            InvalidDataAccessApiUsageException ex,
            WebRequest request) {

        Throwable cause = ex.getCause();
        if (cause instanceof IllegalArgumentException) {
            String message = cause.getMessage();
            ErrorResponse body = new ErrorResponse(
                    message
            );
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(body);
        }

        return handleGenericException(ex, request);
    }


    @ExceptionHandler({UserAlreadyExistsException.class, EntityExistsException.class})
    public ResponseEntity<ErrorResponse> handleEntityExistsException(
            Exception ex, WebRequest request) {
        log.warn("Сущность существует: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    @ExceptionHandler({EntityNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(
            EntityNotFoundException ex, WebRequest request) {
        log.warn("Ресурс не найден: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFoundException(
            UserNotFoundException ex, WebRequest request) {
        log.warn("Пользователь не найден: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    @ExceptionHandler({InvalidCredentialsException.class, BadCredentialsException.class})
    public ResponseEntity<ErrorResponse> handleInvalidCredentials(
            Exception ex, WebRequest request) {
        log.warn("Ошибка аутентефикации: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                "Неверный логин или пароль"
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTokenException(
            InvalidTokenException ex, WebRequest request) {
        log.warn("Невалидный токен: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex,
            WebRequest request) {
        log.warn("Доступ запрещён: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                ex.getMessage()
        );

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorResponse);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, WebRequest request) {
        log.error("Произошла непредвиденная ошибка", ex);

        ErrorResponse errorResponse = new ErrorResponse(
                "Произошла непредвиденная ошибка"
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex, WebRequest request) {

        log.warn("Неверный формат JSON или число вне диапазона: {}", ex.getMessage());

        String msg = ex.getMostSpecificCause().getMessage();

        ErrorResponse errorResponse = new ErrorResponse(
                "Неверно состалвенный запрос: %s".formatted(msg)
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(InvalidDataException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDataException(
            InvalidDataException ex, WebRequest request) {

        log.warn("Невалидные данные в запросе: {}", ex.getMessage());
        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            WebRequest request) {

        String parameterName = ex.getName();
        Object invalidValue = ex.getValue();
        Class<?> requiredTypeClass = ex.getRequiredType();

        String requiredTypeName = (requiredTypeClass != null) ? requiredTypeClass.getSimpleName() : "Неизвестно";

        String msg = String.format(
                "Параметр '%s' имеет недопустимое значение '%s'. Требуемый тип — %s.",
                parameterName,
                invalidValue,
                requiredTypeName
        );

        log.warn("MethodArgumentTypeMismatch: {}", msg, ex);

        ErrorResponse error = new ErrorResponse(msg);
        return ResponseEntity.badRequest().body(error);
    }
}