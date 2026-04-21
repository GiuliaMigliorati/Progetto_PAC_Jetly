package com.jetly.backend.controller;

import com.jetly.backend.dto.BookingRequestDto;
import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.interfaces.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/book")
    public ResponseEntity<Map<String, String>> bookFlight(@Valid @RequestBody BookingRequestDto requestDto) {
        customerService.bookFlight(
            requestDto.jetId(),
            requestDto.from(),
            requestDto.to(),
            requestDto.date(),
            requestDto.passengers(),
            requestDto.username()
        );
        return ResponseEntity.ok(Map.of("status", "success", "message", "Volo prenotato con successo"));
    }

    @GetMapping("/flights")
    public ResponseEntity<List<FlightDto>> getFlights(@RequestParam String username) {
        return ResponseEntity.ok(customerService.getFlightList(username));
    }

    @DeleteMapping("/flights/{id}")
    public ResponseEntity<Map<String, String>> cancelFlight(@PathVariable String id) {
        customerService.cancelFlight(id);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Volo cancellato"));
    }
}
