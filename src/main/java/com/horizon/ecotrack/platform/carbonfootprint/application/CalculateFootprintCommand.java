package com.horizon.ecotrack.platform.carbonfootprint.application;

/**
 * Calculates the footprint of a reporting period with the activity data registered in
 * Emissions Management and the emission factor selected for each record.
 */
public record CalculateFootprintCommand(Long organizationId, String period) {}
