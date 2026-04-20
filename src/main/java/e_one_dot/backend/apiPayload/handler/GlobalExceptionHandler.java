package e_one_dot.backend.apiPayload.handler;

import e_one_dot.backend.apiPayload.exception.BusinessBaseException;
import e_one_dot.backend.apiPayload.exception.ErrorCode;
import e_one_dot.backend.apiPayload.response.ErrorResponseDTO;
import e_one_dot.backend.apiPayload.response.ValidationErrorDetailDTO;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    protected ResponseEntity<ErrorResponseDTO> handle(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.error("HttpRequestMethodNotSupportedException - " + e.getMessage(), e);
        return createErrorResponseEntity(ErrorCode.METHOD_NOT_ALLOWED, request);
    }

    @ExceptionHandler(BusinessBaseException.class)
    protected ResponseEntity<ErrorResponseDTO> handle(BusinessBaseException e, HttpServletRequest request) {
        log.error("BusinessException - " + e.getMessage(), e);
        return createErrorResponseEntity(e.getErrorCode(), request);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity<ErrorResponseDTO> handle(Exception e, HttpServletRequest request) {
        log.error("Exception - " + e.getMessage(), e);
        return createErrorResponseEntity(ErrorCode.INTERNAL_SERVER_ERROR, request);
    }

    //유효성 검증 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    protected ResponseEntity<ErrorResponseDTO> handle(MethodArgumentNotValidException e, HttpServletRequest request) {
        log.error("MethodArgumentNotValidException - {}", e.getMessage(), e);

        List<ValidationErrorDetailDTO> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fieldError -> new ValidationErrorDetailDTO(
                        fieldError.getField(),
                        fieldError.getDefaultMessage()
                ))
                .toList();

        ErrorResponseDTO response = ErrorResponseDTO.of(
                ErrorCode.BAD_REQUEST.getCode(),
                ErrorCode.BAD_REQUEST.getMessage(),
                LocalDateTime.now().toString(),
                request.getRequestURI(),
                errors
        );

        return new ResponseEntity<>(response, ErrorCode.BAD_REQUEST.getHttpStatus());
    }

    private ResponseEntity<ErrorResponseDTO> createErrorResponseEntity(ErrorCode errorCode, HttpServletRequest request) {
        return new ResponseEntity<>(
                ErrorResponseDTO.of(
                        errorCode.getCode(),
                        errorCode.getMessage(),
                        LocalDateTime.now().toString(),
                        request.getRequestURI(),
                        null),
                errorCode.getHttpStatus()
        );
    }
}
