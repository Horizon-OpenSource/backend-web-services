package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import java.math.BigDecimal;

/** Progress of a goal with the latest calculated period (US-40). */
public record ProgressResource(String period, BigDecimal currentValue, BigDecimal percentage) {}
