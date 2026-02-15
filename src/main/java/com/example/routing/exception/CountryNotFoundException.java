package com.example.routing.exception;

/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
public class CountryNotFoundException extends RuntimeException {
    public CountryNotFoundException(String code) {
        super("Country not found: " + code);
    }
}

