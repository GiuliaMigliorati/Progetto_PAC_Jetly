package com.jetly.backend.controller;

import com.jetly.backend.dto.FlightBookingDto;
import com.jetly.backend.dto.FlightDto;
import com.jetly.backend.interfaces.CustomerService;
import com.jetly.backend.interfaces.FlightService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flights")
public class FlightController {

    private final FlightService flightService;
    private final CustomerService customerService;

    @Autowired
    public FlightController(FlightService flightService, CustomerService customerService) {
        this.flightService = flightService;
        this.customerService = customerService;
    }

    @GetMapping("/airports/all")
    public ResponseEntity<List<com.jetly.backend.dto.AirportDto>> getAllAirports() {
        return ResponseEntity.ok(flightService.getAvailableAirports(null));
    }

    @GetMapping("/airports/{city}")
    public ResponseEntity<List<com.jetly.backend.dto.AirportDto>> getAirports(@PathVariable String city) {
        return ResponseEntity.ok(flightService.getAvailableAirports(city));
    }

    @GetMapping("/cities")
    public ResponseEntity<List<String>> getCities() {
        return ResponseEntity.ok(flightService.getAvailableCities());
    }

    @PostMapping("/book")
    public ResponseEntity<Map<String, String>> bookFlight(@Valid @RequestBody FlightBookingDto bookingDto) {
        customerService.bookFlight(
            bookingDto.jetId(),
            bookingDto.fromIATA(),
            bookingDto.toIATA(),
            bookingDto.date(),
            bookingDto.passengers(),
            bookingDto.username()
        );
        return ResponseEntity.ok(Map.of("status", "success", "message", "Prenotazione effettuata"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteFlight(@PathVariable String id) {
        customerService.cancelFlight(id);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Volo eliminato"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateFlight(@PathVariable String id, @Valid @RequestBody FlightDto flightDto) {
        customerService.editFlight(id, flightDto);
        return ResponseEntity.ok(Map.of("status", "success", "message", "Volo aggiornato"));
    }

    @GetMapping("/user/{username}")
    public ResponseEntity<List<FlightDto>> getUserBookings(@PathVariable String username) {
        return ResponseEntity.ok(customerService.getFlightList(username));
    }
}
