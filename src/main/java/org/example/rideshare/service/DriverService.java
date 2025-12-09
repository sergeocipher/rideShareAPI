package org.example.rideshare.service;

import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.repository.RideRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DriverService {
    @Autowired
    private RideRepository rideRepository;

    public List<RideResponse> getPendingRides() {
        return rideRepository.findByStatus("REQUESTED")
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public RideResponse acceptRide(String rideId, String driverId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("REQUESTED")) {
            throw new BadRequestException("Only requested rides can be accepted");
        }

        ride.setDriverId(driverId);
        ride.setStatus("ACCEPTED");

        Ride savedRide = rideRepository.save(ride);
        return mapToResponse(savedRide);
    }

    public List<RideResponse> getDriverRides(String driverId) {
        return rideRepository.findByDriverId(driverId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private RideResponse mapToResponse(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getUserId(),
                ride.getDriverId(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                ride.getStatus(),
                ride.getCreatedAt(),
                ride.getCompletedAt()
        );
    }
}