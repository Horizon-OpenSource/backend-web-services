package com.horizon.ecotrack.platform.iam.infrastructure.email;

public class EmailDeliveryException extends RuntimeException {

    public EmailDeliveryException() {
        super("Email delivery is currently unavailable");
    }
}