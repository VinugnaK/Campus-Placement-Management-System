package com.application.project.PanAvaiOnPut;

import com.application.project.model.OnlineAvailabilityRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/panelavailupdateonline")
public class PanelAvailabilityOnlineController {

    private final PanelAvailabilityOnlineService service;

    public PanelAvailabilityOnlineController(PanelAvailabilityOnlineService service) {
        this.service = service;
    }

    @PutMapping("/online/drives/{driveId}/availability")
    @ResponseStatus(HttpStatus.OK)
    public void updateOnlineAvailability(
            @PathVariable Integer driveId,
            @Valid @RequestBody OnlineAvailabilityRequest request) {

        service.updateAvailability(driveId, request);
    }
}