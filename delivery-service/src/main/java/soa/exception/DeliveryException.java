package soa.exception;

import org.springframework.http.HttpStatus;

public class DeliveryException extends RuntimeException {
    private final HttpStatus status;
    public DeliveryException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
    public HttpStatus getStatus() { return status; }
}
