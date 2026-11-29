package com.horizon.ecotrack.platform.dataintegration.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** A row that could not be registered and the reason, so the user can correct it. */
@Embeddable
public class RowIssue {
    @Column(name = "line_number", nullable = false) // ROW_NUMBER is a reserved word in MySQL 8
    private int rowNumber;
    @Column(nullable = false, length = 255)
    private String message;

    protected RowIssue() {}

    public RowIssue(int rowNumber, String message) {
        if (rowNumber < 1) throw new IllegalArgumentException("rowNumber must be positive");
        if (message == null || message.isBlank()) throw new IllegalArgumentException("message is required");
        this.rowNumber = rowNumber;
        this.message = message.length() > 255 ? message.substring(0, 255) : message;
    }

    public int getRowNumber() { return rowNumber; }
    public String getMessage() { return message; }
}
