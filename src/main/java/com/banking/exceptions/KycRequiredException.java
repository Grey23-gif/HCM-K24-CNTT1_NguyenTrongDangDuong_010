package com.banking.exceptions;

public class KycRequiredException extends BusinessException {
    public KycRequiredException(String message) {
        super(403, message);
    }
}
