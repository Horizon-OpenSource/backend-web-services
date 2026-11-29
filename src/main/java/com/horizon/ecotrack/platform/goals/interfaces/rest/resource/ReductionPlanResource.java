package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import java.math.BigDecimal;
import java.util.List;

/** @param completionPercentage share of completed initiatives; null when the plan has none */
public record ReductionPlanResource(String id, String name, String description, String responsible,
                                    BigDecimal completionPercentage, List<EnvironmentalInitiativeResource> initiatives) {}
