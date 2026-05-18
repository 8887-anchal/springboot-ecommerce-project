package com.demo.dto;

import java.time.LocalDateTime;

public record ErrorResponse(
	    int status, 
	    String message, 
	    Object details, 
	    LocalDateTime timestamp // Add as a field so it shows in JSON
	) {
	    public ErrorResponse(int status, String message, Object details) {
	        this(status, message, details, LocalDateTime.now());
	    }
	}
