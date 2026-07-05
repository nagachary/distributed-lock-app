package com.naga.distributedlockapp.controller;

import com.naga.distributedlockapp.model.AssignmentStatus;
import com.naga.distributedlockapp.model.TripAssignmentRequest;
import com.naga.distributedlockapp.model.TripAssignmentResponse;
import com.naga.distributedlockapp.service.TripAssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/trip")
public class TripAssignmentController {

    private static final Logger logger = LoggerFactory.getLogger(TripAssignmentController.class.getName());

    private final TripAssignmentService assignmentService;
    public TripAssignmentController(TripAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping("/assign")
    public TripAssignmentResponse assign(@RequestBody TripAssignmentRequest request) {
        String tripId = UUID.randomUUID().toString();
        logger.debug("Trip assignment request received. driverId: {}, riderId: {}, tripId: {}", request.driverId(), request.riderId(), tripId);

        boolean assigned = assignmentService.assignDriver(request.driverId(),request.riderId(), tripId );
        if(assigned) {
            return new TripAssignmentResponse(request.riderId(), request.driverId(), tripId, AssignmentStatus.ASSIGNED,
                    "Driver " + request.driverId() + " assigned to rider " + request.riderId());
        }

        return new TripAssignmentResponse(request.riderId(), request.driverId(), tripId, AssignmentStatus.UNAVAILABLE,
                "Driver " + request.driverId() + " unavailable try another driver");
    }

}
