package com.naga.distributedlockapp.model;

public record TripAssignmentResponse(String riderId, String driverId, String tripId, AssignmentStatus status, String message){
}
