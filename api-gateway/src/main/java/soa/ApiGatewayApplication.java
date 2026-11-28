package soa;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * API Gateway — the single public entry point.
 * Built on Spring WebFlux (Netty), NOT the Servlet/Tomcat stack.
 * Routes are defined in application.properties under
 *   spring.cloud.gateway.server.webflux.routes[*]
 */
@SpringBootApplication
public class ApiGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
