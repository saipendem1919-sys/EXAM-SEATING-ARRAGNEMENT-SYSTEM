package com.exam.exception;

public class CapacityExceededException extends Exception {

    public CapacityExceededException() {
        super();
    }

    public CapacityExceededException(String message) {
        super(message);
    }
}