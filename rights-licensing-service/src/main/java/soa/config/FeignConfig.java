package soa.config;

import feign.RequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Global Feign configuration.
 * Adds X-Internal-Key to every outbound Feign call so downstream services'
 * InternalKeyFilter accepts the request.
 */
@Configuration
public class FeignConfig {

    private final String internalApiKey;

    public FeignConfig(@Value("${internal.api-key}") String internalApiKey) {
        this.internalApiKey = internalApiKey;
    }

    @Bean
    public RequestInterceptor internalKeyInterceptor() {
        return template -> template.header("X-Internal-Key", internalApiKey);
    }
}
