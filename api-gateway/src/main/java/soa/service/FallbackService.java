package soa.service;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;


@Service
public class FallbackService {

    public Map<String, Object> buildFallbackResponse(String path) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status",    503);
        body.put("error",     "Service Unavailable");
        body.put("message",   "The downstream service is temporarily unavailable. "
                             + "Circuit breaker is open. Please retry in a few seconds.");
        body.put("path",      path);
        body.put("timestamp", LocalDateTime.now().toString());
        return body;
    }
}
