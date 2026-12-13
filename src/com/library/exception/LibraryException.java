package com.library.exception;

/**
 * Base runtime exception for domain errors within the Library Management System.
 */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
