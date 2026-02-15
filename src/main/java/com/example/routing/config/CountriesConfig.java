package com.example.routing.config;

import com.example.routing.model.Country;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
@Configuration
@ConditionalOnProperty(
        name = "countries.data.enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class CountriesConfig {

    @Value("${countries.data.url}")
    private String countriesUrl;

    @Bean
    public Map<String, Set<String>> countryGraph(ObjectMapper mapper) {
        try {
            RestTemplate restTemplate = new RestTemplate();

            String json = restTemplate.getForObject(countriesUrl, String.class);

            Country[] countries = mapper.readValue(json, Country[].class);

            return buildGraph(countries);

        } catch (Exception ex) {
            throw new IllegalStateException("Failed to load countries data", ex);
        }
    }


    private Map<String, Set<String>> buildGraph(Country[] countries) {
        Map<String, Set<String>> graph = new HashMap<>();

        for (Country country : countries) {
            graph.putIfAbsent(country.cca3(), new HashSet<>());
        }

        for (Country country : countries) {
            String code = country.cca3();

            if (country.borders() == null) continue;

            for (String border : country.borders()) {
                graph.get(code).add(border);
                graph.computeIfAbsent(border, k -> new HashSet<>())
                        .add(code);
            }
        }

        return graph.entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        e -> Set.copyOf(e.getValue())
                ));
    }
}

