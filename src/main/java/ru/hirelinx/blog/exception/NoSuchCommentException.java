package ru.hirelinx.blog.exception;

public class NoSuchCommentException extends RuntimeException {
    public NoSuchCommentException(String message) {
        super(message);
    }
}
