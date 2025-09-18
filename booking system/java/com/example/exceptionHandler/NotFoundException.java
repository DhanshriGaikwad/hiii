package com.example.exceptionHandler;

public class NotFoundException extends RuntimeException{

	public NotFoundException(String message) {
        super(message);
    }

}
