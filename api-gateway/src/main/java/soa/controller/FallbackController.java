package soa.controller;

import soa.service.FallbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Circuit breaker fallback endpoint.
 * When Resilience4j opens the circuit for a downstream service, Spring Cloud
 * Gateway redirects to forward:/fallback and this controller responds with
 * a human-readable 503 JSON body instead of a connection-refused error.
 *
 * Handles all HTTP methods (GET, POST, PUT, DELETE, …) via @RequestMapping
 * without a method attribute.
 */
@RestController
public class FallbackController {

    private final FallbackService fallbackService;

    public FallbackController(FallbackService fallbackService) {
        this.fallbackService = fallbackService;
    }

    @RequestMapping("/fallback")
    public Mono<ResponseEntity<Map<String, Object>>> fallback(ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();
        Map<String, Object> body = fallbackService.buildFallbackResponse(path);
        return Mono.just(ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(body));
    }
}
