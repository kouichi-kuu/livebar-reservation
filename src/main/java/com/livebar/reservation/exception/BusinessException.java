package com.livebar.reservation.exception;

// 業務エラー専用の例外クラス
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}