package ru.hirelinx.blog.exception;

public class NoSuchPostException extends RuntimeException {
    public NoSuchPostException(String message) {
        super(message);
    }
}
