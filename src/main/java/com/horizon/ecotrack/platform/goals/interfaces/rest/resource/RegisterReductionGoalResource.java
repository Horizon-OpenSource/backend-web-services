package com.horizon.ecotrack.platform.goals.interfaces.rest.resource;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Reduction goal to register (US-21). Values are in kgCO2e.")
public record RegisterReductionGoalResource(
        @Schema(example = "1") @NotNull @Positive Long organizationId,
        @Schema(example = "Reduce total emissions 20% by 2027") @NotBlank @Size(max = 120) String name,
        @Schema(example = "TOTAL_EMISSIONS", allowableValues = {"TOTAL_EMISSIONS", "SCOPE_1", "SCOPE_2", "SCOPE_3"})
        @NotBlank @Pattern(regexp = "TOTAL_EMISSIONS|SCOPE_[123]") String indicator,
        @Schema(example = "12000") @NotNull @Positive BigDecimal baselineValue,
        @Schema(example = "9600") @NotNull @PositiveOrZero BigDecimal targetValue,
        @Schema(example = "2027-12-31") @NotNull LocalDate targetDate) {}
