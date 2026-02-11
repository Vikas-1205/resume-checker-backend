package com.resumeanalyzer.exception;

public class ResumeNotFoundException extends RuntimeException {

    public ResumeNotFoundException(String id) {
        super("Resume analysis not found with id: " + id);
    }
}
