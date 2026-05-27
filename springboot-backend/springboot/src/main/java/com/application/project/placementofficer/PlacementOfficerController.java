package com.application.project.placementofficer;

import com.application.project.api.PlacementofficersApi;
import com.application.project.model.PlacementOfficer; // This is the Model/DTO
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class PlacementOfficerController implements PlacementofficersApi {

    @Autowired
    private PlacementOfficerService service;

    // --- MAPPING HELPERS ---

    private PlacementOfficer mapToModel(com.application.project.placementofficer.PlacementOfficer entity) {
        if (entity == null) return null;
        PlacementOfficer model = new PlacementOfficer();
        model.setId(entity.getId());
        model.setName(entity.getName());
        model.setPhoneNumber(entity.getPhoneNumber());
        model.setEmail(entity.getEmail());
        if (entity.getCollege() != null) {
            model.setCollegeId(entity.getCollege().getId());
        }
        return model;
    }

    private com.application.project.placementofficer.PlacementOfficer mapToEntity(PlacementOfficer model) {
        com.application.project.placementofficer.PlacementOfficer entity = new com.application.project.placementofficer.PlacementOfficer();
        entity.setName(model.getName());
        entity.setPhoneNumber(model.getPhoneNumber());
        entity.setEmail(model.getEmail());
        return entity;
    }

    // --- INTERFACE IMPLEMENTATIONS ---

    @Override
    public ResponseEntity<PlacementOfficer> assignPlacementOfficer(@Valid PlacementOfficer placementOfficer) {
        // Converting Model to Entity
        com.application.project.placementofficer.PlacementOfficer entity = mapToEntity(placementOfficer);
        
        // Using service to handle logic and college lookup
        com.application.project.placementofficer.PlacementOfficer saved = 
            service.createPlacementOfficer(entity, placementOfficer.getCollegeId());
            
        return ResponseEntity.ok(mapToModel(saved));
    }

    @Override
    public ResponseEntity<PlacementOfficer> getOfficerProfile(Integer id) {
        com.application.project.placementofficer.PlacementOfficer entity = service.getPlacementOfficerById(id);
        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Officer not found");
        }
        return ResponseEntity.ok(mapToModel(entity));
    }

    @Override
    public ResponseEntity<List<PlacementOfficer>> getOfficersByInstitution(Integer collegeId) {
        List<com.application.project.placementofficer.PlacementOfficer> entities = 
            service.getPlacementOfficersByCollegeId(collegeId);
            
        return ResponseEntity.ok(entities.stream().map(this::mapToModel).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<List<PlacementOfficer>> listAllOfficers(String collegename) {
        List<com.application.project.placementofficer.PlacementOfficer> entities = service.getAllPlacementOfficers();
        
        if (collegename != null && !collegename.isBlank()) {
            entities = entities.stream()
                .filter(o -> o.getCollege() != null && o.getCollege().getName().equalsIgnoreCase(collegename))
                .collect(Collectors.toList());
        }

        return ResponseEntity.ok(entities.stream().map(this::mapToModel).collect(Collectors.toList()));
    }

    @Override
    public ResponseEntity<Void> removeOfficerRecord(Integer id) {
        try {
            service.deletePlacementOfficer(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            // Handling the "Fixed Table" logic where deletion is blocked by foreign keys
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cannot delete fixed officer record linked to a drive.");
        }
    }

    @Override
    public ResponseEntity<PlacementOfficer> updateOfficerContact(Integer id, @Valid PlacementOfficer placementOfficer) {
        com.application.project.placementofficer.PlacementOfficer updatedData = mapToEntity(placementOfficer);
        
        com.application.project.placementofficer.PlacementOfficer result = 
            service.updatePlacementOfficer(id, updatedData, placementOfficer.getCollegeId());
            
        return ResponseEntity.ok(mapToModel(result));
    }
}