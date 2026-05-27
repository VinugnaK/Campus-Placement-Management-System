package com.application.project.OnlineSlot;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/onlineslots")
public class OnlineSlotController {

    private final OnlineSlotService service;

    public OnlineSlotController(OnlineSlotService service) {
        this.service = service;
    }

    // ================= CREATE =================
    @PostMapping
    public OnlineSlot create(@Valid @RequestBody OnlineSlot onlineSlot) {
        return service.createOnlineSlot(onlineSlot);
    }

    // ================= READ ALL =================
    @GetMapping
    public List<OnlineSlot> getAll() {
        return service.getAllOnlineSlots();
    }

    // ================= READ BY ID =================
    @GetMapping("/{id}")
    public OnlineSlot getById(@PathVariable Integer id) {
        return service.getOnlineSlotById(id);
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public OnlineSlot update(
            @PathVariable Integer id,
            @Valid @RequestBody OnlineSlot onlineSlot) {
        return service.updateOnlineSlot(id, onlineSlot);
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public String delete(@PathVariable Integer id) {
        service.deleteOnlineSlot(id);
        return "OnlineSlot deleted successfully";
    }
}
