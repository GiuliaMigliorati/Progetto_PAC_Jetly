package com.jetly.backend.controller;

import com.jetly.backend.dto.JetDto;
import com.jetly.backend.dto.OwnerDashboardDto;
import com.jetly.backend.interfaces.OwnerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    private final OwnerService ownerService;

    @Autowired
    public OwnerController(OwnerService ownerService) {
        this.ownerService = ownerService;
    }

    @GetMapping("/stats")
    public ResponseEntity<OwnerDashboardDto> getStats(@RequestParam String username) {
        OwnerDashboardDto stats = ownerService.getDashboardStats(username);
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/jet")
    public ResponseEntity<Map<String, String>> addJet(@Valid @RequestBody JetDto jetDto) {
        ownerService.addJet(jetDto);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Jet aggiunto"));
    }

    @DeleteMapping("/jet/{id}")
    public ResponseEntity<Map<String, String>> removeJet(@PathVariable String id) {
        ownerService.removeJet(id);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Jet rimosso"));
    }

    @PostMapping("/jet/{id}/toggle-standby")
    public ResponseEntity<Map<String, String>> toggleStandBy(@PathVariable String id) {
        ownerService.toggleStandBy(id);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Stato standby aggiornato"));
    }

    @GetMapping("/models")
    public ResponseEntity<List<String>> getModels() {
        return ResponseEntity.ok(ownerService.getJetModels());
    }
}
