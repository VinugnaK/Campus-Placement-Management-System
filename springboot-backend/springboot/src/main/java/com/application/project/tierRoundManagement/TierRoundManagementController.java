

package com.application.project.tierRoundManagement;

import com.application.project.model.TierFullResponse;
import com.application.project.model.TierRequest;
import com.application.project.model.TierResponse;
import com.application.project.api.TierRoundManagementApi;
import com.application.project.model.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class TierRoundManagementController implements TierRoundManagementApi {

    private final TierRoundManagementService service;

    public TierRoundManagementController(TierRoundManagementService service) {
        this.service = service;
    }

    @Override
    public ResponseEntity<List<TierFullResponse>> getAllTiers() {
        return ResponseEntity.ok(service.getAllTiers());
    }

    @Override
    public ResponseEntity<TierResponse> createTier(TierRequest tierRequest) {
        return ResponseEntity.status(201)
                .body(service.createTier(tierRequest));
    }

    @Override
    public ResponseEntity<Void> deleteTier(Long tierId) {
        service.deleteTier(tierId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<Void> addRound(Long tierId, TierRoundRequest request) {
        service.addRound(tierId, request);
        return ResponseEntity.status(201).build();
    }

    @Override
    public ResponseEntity<Void> reorderRounds(Long tierId, RoundReorderRequest request) {
        service.reorderRounds(tierId, request);
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<Void> deleteRoundFromTier(Long tierId, Long roundId) {
        service.deleteRoundFromTier(tierId, roundId);
        return ResponseEntity.noContent().build();
    }
}


