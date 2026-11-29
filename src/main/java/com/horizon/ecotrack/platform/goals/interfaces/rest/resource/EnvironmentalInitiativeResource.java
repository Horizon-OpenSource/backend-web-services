package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import java.math.BigDecimal;

public record EnvironmentalInitiativeResource(String id, String name, String description, BigDecimal expectedReduction,
                                              String status) {}
