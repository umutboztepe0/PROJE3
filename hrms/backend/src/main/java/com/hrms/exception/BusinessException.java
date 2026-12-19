package com.hrms.exception;

/** İş kuralı ihlalleri (örn. yetersiz izin bakiyesi, çakışan talep). HTTP 400 döner. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
