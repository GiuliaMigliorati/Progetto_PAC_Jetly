package com.jetly.backend.controller;

import com.jetly.backend.dto.BookingRequestDto;
import com.jetly.backend.dto.OptimizationDto;
import com.jetly.backend.interfaces.UtilityService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/utility")
public class UtilityController {

    private final UtilityService utilityService;

    @Autowired
    public UtilityController(UtilityService utilityService) {
        this.utilityService = utilityService;
    }

    @PostMapping("/optimize")
    public ResponseEntity<OptimizationDto> optimize(@Valid @RequestBody BookingRequestDto requestDto) {
        OptimizationDto result = utilityService.optimize(
            requestDto.from(),
            requestDto.to(),
            requestDto.date(),
            requestDto.passengers()
        );
        return ResponseEntity.ok(result);
    }

    @PostMapping("/search")
    public ResponseEntity<java.util.List<OptimizationDto>> search(@Valid @RequestBody BookingRequestDto requestDto) {
        java.util.List<OptimizationDto> results = utilityService.search(
            requestDto.from(),
            requestDto.to(),
            requestDto.date(),
            requestDto.passengers()
        );
        return ResponseEntity.ok(results);
    }

    @GetMapping("/distance")
    public ResponseEntity<Double> getDistance(@RequestParam String from, @RequestParam String to) {
        return ResponseEntity.ok(utilityService.getAirportDistance(from, to));
    }
}
