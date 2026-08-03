package com.guardians.exception;

import com.guardians.dto.common.ErrorResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResult> handleValidationException(MethodArgumentNotValidException e) {
        List<String> errors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.toList());

        ErrorResult errorResult = ErrorResult.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(ErrorCode.NOT_VALID_ARGUMENT.getCode())
                .message(String.join(", ", errors))
                .build();

        return ResponseEntity.status(ErrorCode.NOT_VALID_ARGUMENT.getHttpStatus()).body(errorResult);
    }

    // RequestParam - 필수 파라미터 누락 or 이름 틀림
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResult> handleMissingParam(MissingServletRequestParameterException e) {
        ErrorResult errorResult = ErrorResult.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(ErrorCode.NOT_VALID_ARGUMENT.getCode())
                .message(String.join( ", ", ErrorCode.NOT_VALID_ARGUMENT.getMessage(), e.getMessage()))
                .build();

        return ResponseEntity.status(ErrorCode.NOT_VALID_ARGUMENT.getHttpStatus()).body(errorResult);
    }

    // RequestParam 파라미터 타입이 잘못된 경우 (예: id=abc, but id is Long)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResult> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        ErrorResult errorResult = ErrorResult.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .errorCode(ErrorCode.NOT_VALID_ARGUMENT.getCode())
                .message(String.join( ", ", ErrorCode.NOT_VALID_ARGUMENT.getMessage(), e.getMessage()))
                .build();

        return ResponseEntity.status(ErrorCode.NOT_VALID_ARGUMENT.getHttpStatus()).body(errorResult);
    }


    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResult> handleCustomException(CustomException e) {
        ErrorCode code = e.getErrorCode();

        ErrorResult error = new ErrorResult(
                code.getHttpStatus().value(),
                code.getCode(),
                code.getMessage()
        );

        return ResponseEntity.status(code.getHttpStatus()).body(error);
    }

    // 잡히지 않고 남아있는 DB 제약 위반(동시 요청 레이스 등)을 500 스택트레이스 대신 409로 응답한다.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResult> handleDataIntegrityViolation(DataIntegrityViolationException e) {
        log.warn("Data integrity violation", e);

        ErrorResult error = new ErrorResult(
                ErrorCode.DUPLICATE_REQUEST.getHttpStatus().value(),
                ErrorCode.DUPLICATE_REQUEST.getCode(),
                ErrorCode.DUPLICATE_REQUEST.getMessage()
        );

        return ResponseEntity.status(ErrorCode.DUPLICATE_REQUEST.getHttpStatus()).body(error);
    }

    // 위에서 다루지 못한 예외가 내부 메시지/스택트레이스를 그대로 노출하지 않도록 마지막에 잡는다.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResult> handleUnexpectedException(Exception e) {
        log.error("Unexpected exception", e);

        ErrorResult error = new ErrorResult(
                ErrorCode.INTERNAL_SERVER_ERROR.getHttpStatus().value(),
                ErrorCode.INTERNAL_SERVER_ERROR.getCode(),
                ErrorCode.INTERNAL_SERVER_ERROR.getMessage()
        );

        return ResponseEntity.status(ErrorCode.INTERNAL_SERVER_ERROR.getHttpStatus()).body(error);
    }
}
