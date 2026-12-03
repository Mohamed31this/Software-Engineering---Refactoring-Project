package com.github.derickfelix.bankapplication.service;

public class AccessDeniedException extends BusinessException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
