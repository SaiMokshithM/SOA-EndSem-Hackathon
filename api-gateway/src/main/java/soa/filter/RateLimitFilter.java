package soa.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
public class RateLimitFilter implements GlobalFilter, Ordered {

    private static final int    MAX_REQUESTS = 60;
    private static final long   WINDOW_MS    = 60_000L;

    // IP → request count this window
    private final ConcurrentHashMap<String, AtomicInteger> counts      = new ConcurrentHashMap<>();
  
    private final ConcurrentHashMap<String, Long>          windowStart = new ConcurrentHashMap<>();

    @Override
    public int getOrder() { return -150; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String ip = resolveIp(exchange);
        long   now = System.currentTimeMillis();

        // Reset window if it has expired
        windowStart.merge(ip, now, (existing, newVal) ->
                (now - existing) >= WINDOW_MS ? now : existing);

        AtomicInteger count = counts.computeIfAbsent(ip, k -> new AtomicInteger(0));

        // If window was just reset, also reset the counter
        if ((now - windowStart.get(ip)) < 1) count.set(0);

        if (count.incrementAndGet() > MAX_REQUESTS) {
            var res = exchange.getResponse();
            res.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            res.getHeaders().add("Retry-After", "60");
            res.getHeaders().add("Content-Type", "application/json");
            var body = res.bufferFactory().wrap(
                    ("{\"status\":429,\"error\":\"Too Many Requests\"," +
                     "\"message\":\"Rate limit exceeded. Max " + MAX_REQUESTS +
                     " requests/minute.\"}").getBytes());
            return res.writeWith(Mono.just(body));
        }

        return chain.filter(exchange);
    }

    private String resolveIp(ServerWebExchange exchange) {
        // Respect X-Forwarded-For if present (behind a load balancer)
        String xff = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) return xff.split(",")[0].trim();
        var addr = exchange.getRequest().getRemoteAddress();
        return addr != null ? addr.getAddress().getHostAddress() : "unknown";
    }
}
