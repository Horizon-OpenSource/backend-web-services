package com.horizon.ecotrack.platform.dataintegration.domain.model;

import java.math.BigDecimal;

/**
 * One activity data record received by Data Integration, before it is registered in Emissions Management.
 *
 * @param rowNumber position of the record in the file or in the request, starting at 1
 */
public record ActivityRow(int rowNumber, String emissionSourceId, String period, BigDecimal quantity, String unit) {}
