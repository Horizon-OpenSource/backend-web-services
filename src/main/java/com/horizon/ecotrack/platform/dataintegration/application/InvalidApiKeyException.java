package com.horizon.ecotrack.platform.dataintegration.application;

/** The API key is missing, unknown or revoked. */
public class InvalidApiKeyException extends RuntimeException {
    public InvalidApiKeyException() { super("The API key is missing, invalid or revoked"); }
}
