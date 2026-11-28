package soa.config;

import soa.filter.CorrelationIdFilter;
import soa.filter.InternalBlockFilter;
import soa.filter.JwtGlobalFilter;
import soa.filter.RateLimitFilter;
import soa.service.AuthValidationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {

    @Bean
    public InternalBlockFilter internalBlockFilter() {
        return new InternalBlockFilter();
    }

    @Bean
    public CorrelationIdFilter correlationIdFilter() {
        return new CorrelationIdFilter();
    }

    @Bean
    public RateLimitFilter rateLimitFilter() {
        return new RateLimitFilter();
    }

    @Bean
    public JwtGlobalFilter jwtGlobalFilter(AuthValidationService authValidationService) {
        return new JwtGlobalFilter(authValidationService);
    }
}
