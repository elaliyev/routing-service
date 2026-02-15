package com.example.routing.exception;

/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
public class NoRouteFoundException extends RuntimeException {
    public NoRouteFoundException(String origin, String destination) {
        super("No land route between " + origin + " and " + destination);
    }
}
