package com.horizon.ecotrack.platform.dataintegration.domain.model;

/** Result of an import batch. */
public enum ImportStatus {
    /** Every row was registered. */
    COMPLETED,
    /** Valid rows were registered and invalid rows were rejected. */
    PARTIALLY_COMPLETED,
    /** No row was registered. */
    REJECTED
}
