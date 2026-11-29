package com.horizon.ecotrack.platform.dataintegration.interfaces.rest.resource;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

/**
 * Activity data sent by an external business system. Records with invalid data do not reject the whole
 * request: they are reported in the issues of the import, with their position in the list (starting at 1).
 */
public record ExternalActivityDataResource(@NotEmpty @Size(max = 1000) List<Item> records) {
    public record Item(String emissionSourceId, String period, BigDecimal quantity, String unit) {}
}
