package com.horizon.ecotrack.platform.organization.application.commandservices;

import com.horizon.ecotrack.platform.organization.domain.model.aggregates.Site;
import com.horizon.ecotrack.platform.organization.domain.model.commands.CreateSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.UpdateSiteCommand;
import com.horizon.ecotrack.platform.organization.domain.model.commands.DeleteSiteCommand;

/**
 * Command operations for organization sites.
 *
 * @author Javier Tello Murga
 */
public interface SiteCommandService {

    Site handle(CreateSiteCommand command);

    Site handle(UpdateSiteCommand command);

    void handle(DeleteSiteCommand command);
}
