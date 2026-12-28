package com.example.candidates.exception;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException() {
        super("A candidate with this email already exists.");
    }
}
