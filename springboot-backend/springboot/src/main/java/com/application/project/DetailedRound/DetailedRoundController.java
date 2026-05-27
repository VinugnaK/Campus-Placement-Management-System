package com.application.project.DetailedRound;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/detailedrounds")
public class DetailedRoundController {

    @Autowired
    private DetailedRoundService service;

    // POST: Create a new DetailedRound
    @PostMapping
    public ResponseEntity<DetailedRound> createDetailedRound(@RequestBody DetailedRound detailedRound) {
        DetailedRound savedRound = service.save(detailedRound);
        return new ResponseEntity<>(savedRound, HttpStatus.CREATED); 
    }

    // GET: Retrieve all DetailedRounds
    @GetMapping
    public List<DetailedRound> getAllDetailedRounds() {
        return service.findAll();
    }

    // GET: Retrieve DetailedRound by ID
    @GetMapping("/{id}")
    public ResponseEntity<DetailedRound> getDetailedRoundById(@PathVariable Integer id) {
        DetailedRound round = service.findById(id);
        return ResponseEntity.ok(round);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DetailedRound> updateDetailedRound(
            @PathVariable Integer id,
            @RequestBody DetailedRound updatedRound) {

        DetailedRound result = service.updateDetailedRound(id, updatedRound);
        return ResponseEntity.ok(result);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDetailedRound(@PathVariable Integer id) {

        service.findById(id); // will throw if not found
        service.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}