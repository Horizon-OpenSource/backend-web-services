package com.horizon.ecotrack.platform.organization.application.commandservices;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.BusinessUnit;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateBusinessUnitCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.DeleteBusinessUnitCommand;

public interface BusinessUnitCommandService {

    BusinessUnit handle(CreateBusinessUnitCommand command);

    BusinessUnit handle(UpdateBusinessUnitCommand command);

    void handle(DeleteBusinessUnitCommand command);
}
