package com.horizon.ecotrack.platform.dataintegration.application.acl;

import com.horizon.ecotrack.platform.dataintegration.domain.model.ActivityRow;
import com.horizon.ecotrack.platform.dataintegration.domain.model.IntegrationChannel;
import com.horizon.ecotrack.platform.emissions.interfaces.acl.EmissionsContextFacade;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

/**
 * Anti-corruption layer between Data Integration and Emissions Management. Data Integration never
 * touches the Emissions Management tables: it registers and reads activity data through its published facade.
 */
@Service("dataIntegrationExternalEmissionsService")
public class ExternalEmissionsService {

    /** Emission source as Data Integration needs it. */
    public record SourceReference(String emissionSourceId, Long organizationId, String name, String facilityName,
                                  String scope) {}

    /** Activity data as it is returned to an external system. */
    public record ActivityRecord(String activityDataId, String emissionSourceId, String sourceName, String facilityName,
                                 String scope, String period, BigDecimal quantity, String unit) {}

    private final EmissionsContextFacade emissionsContextFacade;

    public ExternalEmissionsService(EmissionsContextFacade emissionsContextFacade) {
        this.emissionsContextFacade = emissionsContextFacade;
    }

    public Optional<SourceReference> source(String emissionSourceId) {
        return emissionsContextFacade.emissionSourceById(emissionSourceId)
                .map(s -> new SourceReference(s.emissionSourceId(), s.organizationId(), s.name(), s.facilityName(), s.scope()));
    }

    /** Registers the row in Emissions Management with the channel as origin and returns the new identifier. */
    public String register(ActivityRow row, IntegrationChannel channel) {
        return emissionsContextFacade.registerActivityData(row.emissionSourceId(), row.period(), row.quantity(), row.unit(),
                channel.name());
    }

    public List<ActivityRecord> activityDataOf(Long organizationId, String period) {
        return emissionsContextFacade.activityDataOf(organizationId, period).stream()
                .map(a -> new ActivityRecord(a.activityDataId(), a.emissionSourceId(), a.sourceName(), a.facilityName(),
                        a.scope(), a.period(), a.quantity(), a.unit()))
                .toList();
    }
}
