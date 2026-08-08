package com.gowtham.url_shortener.exception;

public class ShortCodeAlreadyExistsException extends RuntimeException {

    public ShortCodeAlreadyExistsException(String message) {
        super(message);
    }
}