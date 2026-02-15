package com.example.routing.service;

import com.example.routing.exception.CountryNotFoundException;
import com.example.routing.exception.NoRouteFoundException;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author Elvin Aliyev
 * @date 2026.02.15
 */
@Service
public class RoutingService {

    private final Map<String, Set<String>> graph;

    public RoutingService(Map<String, Set<String>> graph) {
        this.graph = graph;
    }

    public List<String> findRoute(String origin, String destination) {

        String start = normalizeAndValidate(origin);
        String end = normalizeAndValidate(destination);

        if (start.equals(end)) {
            return List.of(start);
        }

        return bfs(start, end);
    }

    private List<String> bfs(String origin, String destination) {

        Queue<String> queue = new ArrayDeque<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            for (String neighbor : graph.getOrDefault(current, Set.of())) {

                if (!visited.add(neighbor)) continue;

                parent.put(neighbor, current);

                if (neighbor.equals(destination)) {
                    return buildPath(parent, destination);
                }

                queue.add(neighbor);
            }
        }

        throw new NoRouteFoundException(origin, destination);
    }

    private List<String> buildPath(Map<String, String> parent,
                                   String destination) {

        LinkedList<String> path = new LinkedList<>();
        String step = destination;

        while (step != null) {
            path.addFirst(step);
            step = parent.get(step);
        }

        return List.copyOf(path);
    }

    private String normalizeAndValidate(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Country code must not be blank");
        }

        String normalized = code.trim().toUpperCase(Locale.ROOT);

        if (!graph.containsKey(normalized)) {
            throw new CountryNotFoundException(normalized);
        }

        return normalized;
    }
}


