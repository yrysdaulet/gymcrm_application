package com.epam.gymcrm.application.exception;
public class AuthenticationException extends RuntimeException {
    public AuthenticationException(String msg) { super(msg); }
}