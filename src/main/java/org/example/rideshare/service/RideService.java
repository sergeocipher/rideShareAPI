package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.model.Ride;
    import org.example.rideshare.repository.RideRepository;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Service;
    import java.time.LocalDateTime;
    import java.util.List;

    @Service
    public class RideService {
        @Autowired
        private RideRepository rideRepository;

        public RideResponse createRide(CreateRideRequest request, String userId) {
            Ride ride = new Ride();
            ride.setUserId(userId);
            ride.setPickupLocation(request.getPickupLocation());
            ride.setDropLocation(request.getDropLocation());
            ride.setStatus("REQUESTED");
            ride.setCreatedAt(LocalDateTime.now());

        Ride savedRide = rideRepository.save(ride);
        return mapToResponse(savedRide);
    }

    public List<RideResponse> getUserRides(String userId) {
        return rideRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public RideResponse completeRide(String rideId) {
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));

        if (!ride.getStatus().equals("ACCEPTED")) {
            throw new BadRequestException("Only accepted rides can be completed");
        }

        ride.setStatus("COMPLETED");
        ride.setCompletedAt(LocalDateTime.now());

        Ride savedRide = rideRepository.save(ride);
        return mapToResponse(savedRide);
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