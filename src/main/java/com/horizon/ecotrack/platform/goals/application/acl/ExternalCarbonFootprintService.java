package com.horizon.ecotrack.platform.goals.application.acl;

import com.horizon.ecotrack.platform.carbonfootprint.interfaces.acl.CarbonFootprintContextFacade;
import com.horizon.ecotrack.platform.goals.domain.model.GoalIndicator;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer between Goals and Reduction Plans and Carbon Footprint Calculation.
 * It translates the official footprint results into the emissions measured by a goal indicator.
 */
@Service
public class ExternalCarbonFootprintService {

    /** Latest official emissions of one indicator, in kgCO2e. */
    public record LatestEmissions(String period, BigDecimal kgCo2e) {}

    private final CarbonFootprintContextFacade carbonFootprintContextFacade;

    public ExternalCarbonFootprintService(CarbonFootprintContextFacade carbonFootprintContextFacade) {
        this.carbonFootprintContextFacade = carbonFootprintContextFacade;
    }

    /** Empty when the organization has no calculated period yet. */
    public Optional<LatestEmissions> latestEmissions(Long organizationId, GoalIndicator indicator) {
        return carbonFootprintContextFacade.resultsOf(organizationId).stream().findFirst()
                .map(result -> new LatestEmissions(result.period(), switch (indicator) {
                    case TOTAL_EMISSIONS -> result.totalKgCo2e();
                    case SCOPE_1 -> result.scope1KgCo2e();
                    case SCOPE_2 -> result.scope2KgCo2e();
                    case SCOPE_3 -> result.scope3KgCo2e();
                }));
    }
}
