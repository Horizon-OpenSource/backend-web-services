package com.horizon.ecotrack.platform.carbonfootprint.application.acl;

import com.horizon.ecotrack.platform.carbonfootprint.application.FootprintCalculationService;
import com.horizon.ecotrack.platform.carbonfootprint.application.ResourceNotFoundException;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintCalculation;
import com.horizon.ecotrack.platform.carbonfootprint.domain.model.FootprintScope;
import com.horizon.ecotrack.platform.carbonfootprint.interfaces.acl.CarbonFootprintContextFacade;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Implements the Carbon Footprint Calculation facade using its own application service. */
@Service
public class CarbonFootprintContextFacadeImpl implements CarbonFootprintContextFacade {

    private final FootprintCalculationService calculationService;

    public CarbonFootprintContextFacadeImpl(FootprintCalculationService calculationService) {
        this.calculationService = calculationService;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FootprintResult> resultOf(Long organizationId, String period) {
        try {
            return Optional.of(toResult(organizationId, calculationService.resultsOf(organizationId, period)));
        } catch (ResourceNotFoundException notCalculated) {
            return Optional.empty();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FootprintResult> resultsOf(Long organizationId) {
        return calculationService.latestByPeriod(organizationId).stream()
                .map(calculation -> toResult(organizationId, calculation))
                .toList();
    }

    private static FootprintResult toResult(Long organizationId, FootprintCalculation calculation) {
        return new FootprintResult(calculation.getId(), organizationId, calculation.getPeriod().value(),
                calculation.getCalculatedAt(), calculation.total().kgCo2e(),
                calculation.resultFor(FootprintScope.SCOPE_1).total().kgCo2e(),
                calculation.resultFor(FootprintScope.SCOPE_2).total().kgCo2e(),
                calculation.resultFor(FootprintScope.SCOPE_3).total().kgCo2e());
    }
}
