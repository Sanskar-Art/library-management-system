package com.library.api.dto;

public record ErrorResponse(String error, int status) {

    public ErrorResponse(String error) {
        this(error, 0);
    }
}
