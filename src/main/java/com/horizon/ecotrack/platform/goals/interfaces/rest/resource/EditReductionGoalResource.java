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

@Schema(description = "Editable data of a reduction goal (US-23)")
public record EditReductionGoalResource(
        @NotBlank @Size(max = 120) String name,
        @Schema(allowableValues = {"TOTAL_EMISSIONS", "SCOPE_1", "SCOPE_2", "SCOPE_3"})
        @NotBlank @Pattern(regexp = "TOTAL_EMISSIONS|SCOPE_[123]") String indicator,
        @NotNull @Positive BigDecimal baselineValue,
        @NotNull @PositiveOrZero BigDecimal targetValue,
        @NotNull LocalDate targetDate) {}
