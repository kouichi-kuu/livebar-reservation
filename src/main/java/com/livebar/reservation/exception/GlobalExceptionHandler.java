package com.livebar.reservation.exception;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                GlobalExceptionHandler.class
            );

    // ========================================
    // @Validによる入力チェックエラー
    // ========================================
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handleValidationException(
            MethodArgumentNotValidException e
    ) {

        String message = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getDefaultMessage())
                .orElse("入力内容を確認してください");

        return ResponseEntity.badRequest()
                .body(Map.of(
                    "message", message
                ));
    }

    // ========================================
    // 業務エラー
    // ========================================
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusinessException(
            BusinessException e
    ) {

        String message = e.getMessage();

        if (message == null || message.isBlank()) {
            message = "入力内容を確認してください";
        }

        return ResponseEntity.badRequest()
                .body(Map.of(
                    "message", message
                ));
    }

    // ========================================
    // DB制約違反
    // ========================================
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDataIntegrityException(
            DataIntegrityViolationException e
    ) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of(
                    "message",
                    "登録内容が既存のデータと重複しているか、登録条件を満たしていません"
                ));
    }

    // ========================================
    // 想定外の引数エラー
    // ========================================
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleIllegalArgumentException(
            IllegalArgumentException e
    ) {

        // 詳細な例外メッセージは公開しない
        logger.error(
            "想定外の引数エラーが発生しました。例外クラス: {}",
            e.getClass().getName()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of(
                    "message",
                    "サーバー内部でエラーが発生しました"
                ));
    }
}