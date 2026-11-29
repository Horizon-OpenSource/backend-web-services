package com.horizon.ecotrack.platform.dataintegration.domain.model;

/** The file does not have the structure required to import activity data, so nothing is imported (US-41). */
public class InvalidFileStructureException extends RuntimeException {
    public InvalidFileStructureException(String message) { super(message); }
}
