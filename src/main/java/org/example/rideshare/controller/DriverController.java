package org.example.rideshare.controller;

import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.service.DriverService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/driver")
@CrossOrigin
public class DriverController {
    @Autowired
    private DriverService driverService;

    @GetMapping("/rides/requests")
    public ResponseEntity<List<RideResponse>> getPendingRides() {
        List<RideResponse> rides = driverService.getPendingRides();
        return ResponseEntity.ok(rides);
    }

    @PostMapping("/rides/{rideId}/accept")
    public ResponseEntity<RideResponse> acceptRide(
            @PathVariable String rideId,
            Authentication authentication) {
        String driverId = authentication.getName();
        RideResponse response = driverService.acceptRide(rideId, driverId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my-rides")
    public ResponseEntity<List<RideResponse>> getMyRides(Authentication authentication) {
        String driverId = authentication.getName();
        List<RideResponse> rides = driverService.getDriverRides(driverId);
        return ResponseEntity.ok(rides);
    }
}