package com.example.routing.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public record Country(
        String cca3,
        List<String> borders
) {}
