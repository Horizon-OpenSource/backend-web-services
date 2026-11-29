package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import com.horizon.ecotrack.platform.dataintegration.domain.model.RowIssue;

/** A rejected row: line of the file (or position in the request) and the reason. */
public record RowIssueResource(int rowNumber, String message) {
    public static RowIssueResource from(RowIssue issue) { return new RowIssueResource(issue.getRowNumber(), issue.getMessage()); }
}
