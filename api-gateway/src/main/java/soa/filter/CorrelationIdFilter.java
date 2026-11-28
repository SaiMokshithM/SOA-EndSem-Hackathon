package soa.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

public class CorrelationIdFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(CorrelationIdFilter.class);
    static final String HEADER = "X-Correlation-Id";

    @Override
    public int getOrder() { return -200; }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String correlationId = UUID.randomUUID().toString();

        
        ServerHttpRequest mutatedReq = exchange.getRequest().mutate()
                .header(HEADER, correlationId)
                .build();

       
        exchange.getResponse().getHeaders().add(HEADER, correlationId);

        log.info("[{}] --> {} {}", correlationId,
                exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value());

        return chain.filter(exchange.mutate().request(mutatedReq).build())
                .doOnSuccess(v -> log.info("[{}] <-- {}",
                        correlationId,
                        exchange.getResponse().getStatusCode()));
    }
}
